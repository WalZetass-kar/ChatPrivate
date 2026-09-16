package com.duochat.app.domain.repository

import com.duochat.app.domain.model.Conversation
import com.duochat.app.domain.model.Message
import com.duochat.app.domain.model.Pairing
import com.duochat.app.domain.model.User
import com.duochat.app.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>
    suspend fun signInWithGoogle(idToken: String, email: String, name: String, avatarUrl: String?, status: String? = null): Result<User>
    suspend fun signInWithEmail(email: String, name: String, avatarUrl: String? = null, status: String? = null): Result<User>
    suspend fun logout(): Result<Unit>
    suspend fun updateUserProfile(displayName: String, status: String, avatarUrl: String?): Result<User>
}

sealed interface PairingResult {
    data class Success(val conversationId: String, val partnerUser: User) : PairingResult
    data class InvalidCode(val message: String = "Kode pairing tidak ditemukan.") : PairingResult
    data class Expired(val message: String = "Kode pairing sudah kadaluarsa.") : PairingResult
    data class AlreadyPaired(val message: String = "Akun ini atau pasangan sudah memiliki pasangan aktif.") : PairingResult
    data class Error(val message: String) : PairingResult
}

interface PairingRepository {
    suspend fun generatePairingCode(userId: String): Result<Pairing>
    suspend fun enterPairingCode(userId: String, code: String): PairingResult
    suspend fun checkActivePairing(userId: String): Flow<Pairing?>
    fun observePairing(code: String, currentUserId: String): Flow<PairingResult?>
    suspend fun unpair(userId: String): Result<Unit>
}

interface ChatRepository {
    fun getMessages(conversationId: String): Flow<List<Message>>
    fun getPartnerStatus(partnerId: String): Flow<Pair<Boolean, Long>> // isOnline, lastSeen
    fun getTypingStatus(conversationId: String): Flow<Boolean>
    suspend fun setTyping(conversationId: String, isTyping: Boolean)
    suspend fun sendMessage(
        conversationId: String,
        senderId: String,
        plaintext: String,
        messageType: com.duochat.app.domain.model.MessageType = com.duochat.app.domain.model.MessageType.TEXT,
        replyToMessageId: String? = null,
        replySnippet: String? = null,
        attachmentUrl: String? = null,
        audioDuration: String? = null
    ): Result<Message>
    suspend fun editMessage(messageId: String, newText: String): Result<Unit>
    suspend fun deleteMessage(messageId: String): Result<Unit>
    suspend fun markAsRead(messageId: String): Result<Unit>
}

interface SettingsRepository {
    val userSettings: Flow<UserSettings>
    suspend fun updateSettings(update: (UserSettings) -> UserSettings)
}
