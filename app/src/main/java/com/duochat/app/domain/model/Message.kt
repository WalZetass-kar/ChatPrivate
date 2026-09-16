package com.duochat.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class MessageType {
    TEXT,
    IMAGE,
    AUDIO,
    DOCUMENT,
    LOCATION
}

@Serializable
enum class MessageDeliveryStatus {
    PENDING,
    SENT,
    DELIVERED,
    READ,
    FAILED
}

@Serializable
data class Message(
    val messageId: String,
    val conversationId: String,
    val senderId: String,
    val ciphertext: String,
    val nonce: String = "",
    val plaintext: String = "", // Decrypted client-side only
    val messageType: MessageType = MessageType.TEXT,
    val replyToMessageId: String? = null,
    val replySnippet: String? = null,
    val attachmentUrl: String? = null,
    val audioDuration: String? = null,
    val status: MessageDeliveryStatus = MessageDeliveryStatus.SENT,
    val createdAt: Long = System.currentTimeMillis(),
    val editedAt: Long? = null,
    val deletedAt: Long? = null,
    val readAt: Long? = null,
    val isExpiring: Boolean = false
)
