package com.duochat.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class PairingStatus {
    ACTIVE,
    PAIRED,
    EXPIRED,
    CANCELLED
}

@Serializable
data class Pairing(
    val pairingId: String,
    val code: String,
    val creatorUserId: String,
    val partnerUserId: String? = null,
    val status: PairingStatus = PairingStatus.ACTIVE,
    val expiresAt: Long = System.currentTimeMillis() + 24 * 60 * 60 * 1000L,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class Conversation(
    val conversationId: String,
    val user1Id: String,
    val user2Id: String,
    val pairedAt: Long = System.currentTimeMillis(),
    val lastMessageText: String? = null,
    val lastMessageTime: Long? = null,
    val disappearingHours: Int = 0 // 0 means disabled, 24 = 24h, 168 = 7 days
)

@Serializable
data class Attachment(
    val attachmentId: String,
    val messageId: String,
    val encryptedFileUrl: String,
    val fileType: String,
    val fileSize: Long,
    val thumbnailUrl: String? = null
)

@Serializable
data class UserSettings(
    val userId: String,
    val notificationEnabled: Boolean = true,
    val readReceiptEnabled: Boolean = true,
    val typingIndicatorEnabled: Boolean = true,
    val lastSeenVisibility: Boolean = true,
    val stealthModeEnabled: Boolean = false,
    val ghostNotificationEnabled: Boolean = false,
    val autoScrambleMetadata: Boolean = true,
    val disappearingHours: Int = 0,
    val biometricEnabled: Boolean = true,
    val pinCode: String = "739400"
)
