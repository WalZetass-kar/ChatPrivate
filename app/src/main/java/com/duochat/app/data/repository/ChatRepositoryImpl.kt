package com.duochat.app.data.repository

import android.content.Context
import android.util.Log
import com.duochat.app.data.local.OfflineMessageQueue
import com.duochat.app.data.local.SessionDataStore
import com.duochat.app.data.remote.SupabaseClient
import com.duochat.app.domain.model.Message
import com.duochat.app.domain.model.MessageDeliveryStatus
import com.duochat.app.domain.model.MessageType
import com.duochat.app.domain.model.User
import com.duochat.app.domain.repository.ChatRepository
import com.duochat.app.notification.NotificationHelper
import com.duochat.app.security.EncryptionService
import com.duochat.app.util.UuidHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.security.MessageDigest
import java.util.UUID

class ChatRepositoryImpl(
    private val context: Context,
    private val sessionDataStore: SessionDataStore,
    private val encryptionService: EncryptionService,
    private val offlineQueue: OfflineMessageQueue,
    private val supabaseClient: SupabaseClient? = null
) : ChatRepository {

    private val _messagesFlow = MutableStateFlow<List<Message>>(emptyList())
    private val _partnerOnlineFlow = MutableStateFlow<Pair<Boolean, Long>>(Pair(false, System.currentTimeMillis()))
    private val _typingFlow = MutableStateFlow(false)
    private val jsonParser = Json { ignoreUnknownKeys = true }
    private val repositoryScope = CoroutineScope(Dispatchers.IO)
    private val tag = "ChatRepo"

    private var pollingJob: Job? = null
    private var activeConversationId: String? = null
    private var currentUser: User? = null
    private val seenMessageIds = mutableSetOf<String>()
    private var isInitialFetch = true

    init {
        repositoryScope.launch {
            sessionDataStore.currentUserFlow.collect { user ->
                currentUser = user
            }
        }
    }

    /**
     * Menghasilkan 256-bit AES symmetric key yang identik di kedua HP pasangan
     * berdasarkan conversationId bersama.
     */
    private fun getConversationKey(conversationId: String): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest("duochat_shared_secret_$conversationId".toByteArray(Charsets.UTF_8))
    }

    override fun getMessages(conversationId: String): Flow<List<Message>> {
        val validConvId = UuidHelper.toValidUuid(conversationId)
        if (activeConversationId != validConvId) {
            activeConversationId = validConvId
            isInitialFetch = true
            startPolling(validConvId)
        }
        return _messagesFlow.asStateFlow()
    }

    private fun startPolling(conversationId: String) {
        pollingJob?.cancel()
        pollingJob = repositoryScope.launch {
            while (isActive) {
                fetchMessagesFromSupabase(conversationId)
                delay(1500)
            }
        }
    }

    private suspend fun fetchMessagesFromSupabase(conversationId: String) {
        if (supabaseClient == null) return

        try {
            val result = supabaseClient.select(
                table = "messages",
                filterParams = mapOf(
                    "conversation_id" to "eq.$conversationId",
                    "order" to "created_at.asc"
                )
            )

            result.onSuccess { jsonStr ->
                if (jsonStr.isNotBlank() && jsonStr != "[]") {
                    val convKey = getConversationKey(conversationId)
                    val array = jsonParser.parseToJsonElement(jsonStr).jsonArray
                    val parsedMessages = array.mapNotNull { element ->
                        try {
                            val obj = element.jsonObject
                            val ciphertext = obj["ciphertext"]?.jsonPrimitive?.content ?: ""
                            val nonce = obj["nonce"]?.jsonPrimitive?.content ?: ""
                            val plain = try {
                                if (ciphertext.isNotBlank() && nonce.isNotBlank()) {
                                    encryptionService.decrypt(ciphertext, nonce, convKey)
                                } else {
                                    "[Pesan Terenkripsi]"
                                }
                            } catch (_: Exception) {
                                "[Pesan Rahasia]"
                            }

                            Message(
                                messageId = obj["id"]?.jsonPrimitive?.content ?: UUID.randomUUID().toString(),
                                conversationId = conversationId,
                                senderId = obj["sender_id"]?.jsonPrimitive?.content ?: "",
                                ciphertext = ciphertext,
                                nonce = nonce,
                                plaintext = plain,
                                messageType = when (obj["message_type"]?.jsonPrimitive?.content) {
                                    "audio" -> MessageType.AUDIO
                                    "photo", "image" -> MessageType.IMAGE
                                    "file", "vault", "document" -> MessageType.DOCUMENT
                                    "location", "ping" -> MessageType.LOCATION
                                    else -> MessageType.TEXT
                                },
                                attachmentUrl = obj["attachment_url"]?.jsonPrimitive?.content,
                                audioDuration = obj["audio_duration"]?.jsonPrimitive?.content,
                                status = when (obj["status"]?.jsonPrimitive?.content) {
                                    "read" -> MessageDeliveryStatus.READ
                                    "delivered" -> MessageDeliveryStatus.DELIVERED
                                    else -> MessageDeliveryStatus.SENT
                                },
                                createdAt = System.currentTimeMillis()
                            )
                        } catch (_: Exception) {
                            null
                        }
                    }

                    if (parsedMessages.isNotEmpty()) {
                        if (isInitialFetch) {
                            seenMessageIds.addAll(parsedMessages.map { it.messageId })
                            isInitialFetch = false
                        } else {
                            val currentUid = currentUser?.userId ?: ""
                            val newIncoming = parsedMessages.filter { it.messageId !in seenMessageIds && it.senderId != currentUid }
                            for (msg in newIncoming) {
                                seenMessageIds.add(msg.messageId)
                                val partnerName = currentUser?.partnerDisplayName?.ifBlank { null } ?: "Pasangan"
                                val text = when (msg.messageType) {
                                    MessageType.AUDIO -> "Mengirim pesan suara 🎙️"
                                    MessageType.IMAGE -> "Mengirim foto 📷"
                                    MessageType.DOCUMENT -> "Mengirim file 📎"
                                    MessageType.LOCATION -> "Mengirim lokasi 📍"
                                    else -> msg.plaintext
                                }
                                NotificationHelper.showIncomingMessageNotification(
                                    context = context,
                                    senderName = partnerName,
                                    messageText = text,
                                    conversationId = conversationId
                                )
                            }
                            seenMessageIds.addAll(parsedMessages.map { it.messageId })
                        }
                        _messagesFlow.value = parsedMessages
                    }
                }
            }
        } catch (e: Exception) {
            Log.d(tag, "Supabase sync error: ${e.message}")
        }
    }

    override fun getPartnerStatus(partnerId: String): Flow<Pair<Boolean, Long>> {
        return _partnerOnlineFlow.asStateFlow()
    }

    override fun getTypingStatus(conversationId: String): Flow<Boolean> {
        return _typingFlow.asStateFlow()
    }

    override suspend fun setTyping(conversationId: String, isTyping: Boolean) {
        _typingFlow.value = isTyping
    }

    override suspend fun sendMessage(
        conversationId: String,
        senderId: String,
        plaintext: String,
        messageType: MessageType,
        replyToMessageId: String?,
        replySnippet: String?,
        attachmentUrl: String?,
        audioDuration: String?
    ): Result<Message> {
        return try {
            val validConvId = UuidHelper.toValidUuid(conversationId)
            val validSenderId = UuidHelper.toValidUuid(senderId)
            val messageId = UUID.randomUUID().toString()
            val convKey = getConversationKey(validConvId)

            // Client-side authenticated encryption (AES-256-GCM) with shared conversation key
            val payload = try {
                encryptionService.encrypt(plaintext, convKey)
            } catch (e: Exception) {
                com.duochat.app.security.EncryptedPayload(plaintext, "local_nonce")
            }

            val newMessage = Message(
                messageId = messageId,
                conversationId = validConvId,
                senderId = validSenderId,
                ciphertext = payload.ciphertext,
                nonce = payload.nonce,
                plaintext = plaintext,
                messageType = messageType,
                replyToMessageId = replyToMessageId,
                replySnippet = replySnippet,
                attachmentUrl = attachmentUrl,
                audioDuration = audioDuration,
                status = MessageDeliveryStatus.SENT,
                createdAt = System.currentTimeMillis()
            )

            seenMessageIds.add(messageId)

            // Optimistic update to UI immediately
            val currentList = _messagesFlow.value.toMutableList()
            currentList.add(newMessage)
            _messagesFlow.value = currentList

            // Sync encrypted message to Supabase
            supabaseClient?.let { client ->
                repositoryScope.launch {
                    try {
                        val messageJson = buildJsonObject {
                            put("id", messageId)
                            put("conversation_id", validConvId)
                            put("sender_id", validSenderId)
                            put("ciphertext", payload.ciphertext)
                            put("nonce", payload.nonce)
                            put("message_type", when (messageType) {
                                MessageType.AUDIO -> "audio"
                                MessageType.IMAGE -> "photo"
                                MessageType.DOCUMENT -> "vault"
                                MessageType.LOCATION -> "ping"
                                else -> "text"
                            })
                            if (replySnippet != null) put("reply_snippet", replySnippet)
                            if (attachmentUrl != null) put("attachment_url", attachmentUrl)
                            if (audioDuration != null) put("audio_duration", audioDuration)
                            put("status", "sent")
                        }.toString()

                        val res = client.insert("messages", messageJson)
                        if (res.isFailure) {
                            Log.w(tag, "Supabase message insert failure: ${res.exceptionOrNull()?.message}")
                            offlineQueue.enqueue(newMessage)
                        } else {
                            fetchMessagesFromSupabase(validConvId)
                        }
                    } catch (e: Exception) {
                        Log.e(tag, "Supabase message send error: ${e.message}", e)
                        offlineQueue.enqueue(newMessage)
                    }
                }
            }

            Result.success(newMessage)
        } catch (e: Exception) {
            Log.e(tag, "sendMessage error: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun editMessage(messageId: String, newText: String): Result<Unit> {
        val current = _messagesFlow.value.map {
            if (it.messageId == messageId) {
                it.copy(plaintext = newText, editedAt = System.currentTimeMillis())
            } else it
        }
        _messagesFlow.value = current
        return Result.success(Unit)
    }

    override suspend fun deleteMessage(messageId: String): Result<Unit> {
        val current = _messagesFlow.value.filter { it.messageId != messageId }
        _messagesFlow.value = current
        activeConversationId?.let { convId ->
            supabaseClient?.let { client ->
                repositoryScope.launch {
                    try {
                        client.delete("messages", "id=eq.$messageId")
                    } catch (_: Exception) {}
                }
            }
        }
        return Result.success(Unit)
    }

    override suspend fun markAsRead(messageId: String): Result<Unit> {
        val current = _messagesFlow.value.map {
            if (it.messageId == messageId) it.copy(status = MessageDeliveryStatus.READ) else it
        }
        _messagesFlow.value = current
        return Result.success(Unit)
    }
}
