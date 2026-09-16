package com.duochat.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val userId: String,
    val authId: String = "",
    val name: String,
    val email: String = "",
    val avatarUrl: String? = null,
    val displayName: String = name,
    val status: String = "Lagi santai ✨",
    val lastSeen: Long = System.currentTimeMillis(),
    val isOnline: Boolean = true,
    val partnerId: String? = null,
    val partnerDisplayName: String? = null,
    val partnerAvatarUrl: String? = null,
    val conversationId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
