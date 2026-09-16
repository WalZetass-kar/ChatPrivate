package com.duochat.app.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.duochat.app.data.local.SessionDataStore
import com.duochat.app.data.remote.SupabaseClient
import com.duochat.app.domain.model.User
import com.duochat.app.domain.repository.AuthRepository
import com.duochat.app.util.UuidHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class AuthRepositoryImpl(
    private val context: Context,
    private val sessionDataStore: SessionDataStore,
    private val supabaseClient: SupabaseClient
) : AuthRepository {

    override val currentUser: Flow<User?> = sessionDataStore.currentUserFlow

    override suspend fun signInWithGoogle(
        idToken: String,
        email: String,
        name: String,
        avatarUrl: String?,
        status: String?
    ): Result<User> {
        return try {
            val userId = UUID.randomUUID().toString()
            val user = User(
                userId = userId,
                authId = idToken.take(16),
                name = name.ifBlank { "Kamu" },
                email = email,
                avatarUrl = avatarUrl ?: "🐱",
                displayName = name.ifBlank { "Kamu" },
                status = status ?: "Lagi santai ✨",
                createdAt = System.currentTimeMillis()
            )
            sessionDataStore.saveUser(user)

            // Sync to Supabase profiles
            try {
                val profileJson = buildJsonObject {
                    put("id", userId)
                    put("email", email)
                    put("display_name", user.displayName)
                    put("avatar_url", user.avatarUrl ?: "🐱")
                    put("status_message", user.status)
                    put("is_online", true)
                }.toString()
                supabaseClient.insert("profiles", profileJson)
            } catch (e: Exception) {
                Log.e("AuthRepo", "Supabase profile sync error: ${e.message}")
            }

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signInWithEmail(
        email: String,
        name: String,
        avatarUrl: String?,
        status: String?
    ): Result<User> {
        return try {
            val userId = UUID.randomUUID().toString()
            val user = User(
                userId = userId,
                authId = "email_${System.currentTimeMillis()}",
                name = name.ifBlank { "Kamu" },
                email = email,
                avatarUrl = avatarUrl ?: "🐱",
                displayName = name.ifBlank { "Kamu" },
                status = status ?: "Lagi santai ✨",
                createdAt = System.currentTimeMillis()
            )
            sessionDataStore.saveUser(user)

            // Sync to Supabase profiles
            try {
                val profileJson = buildJsonObject {
                    put("id", userId)
                    put("email", email)
                    put("display_name", user.displayName)
                    put("avatar_url", user.avatarUrl ?: "🐱")
                    put("status_message", user.status)
                    put("is_online", true)
                }.toString()
                supabaseClient.insert("profiles", profileJson)
            } catch (e: Exception) {
                Log.e("AuthRepo", "Supabase profile sync error: ${e.message}")
            }

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            sessionDataStore.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut(): Result<Unit> = logout()

    override suspend fun updateUserProfile(
        displayName: String,
        status: String,
        avatarUrl: String?
    ): Result<User> = withContext(Dispatchers.IO) {
        try {
            val current = sessionDataStore.currentUserFlow.first()
                ?: throw Exception("No user logged in")
            val validUserId = UuidHelper.toValidUuid(current.userId)

            var finalAvatarUrl = avatarUrl ?: current.avatarUrl ?: "🐱"

            // If user selected a local image from gallery (content://)
            if (finalAvatarUrl.startsWith("content://")) {
                try {
                    val uri = Uri.parse(finalAvatarUrl)
                    val inputStream = context.contentResolver.openInputStream(uri)
                    if (inputStream != null) {
                        val avatarFile = File(context.filesDir, "avatar_${validUserId}.jpg")
                        FileOutputStream(avatarFile).use { output ->
                            inputStream.copyTo(output)
                        }
                        inputStream.close()
                        finalAvatarUrl = avatarFile.absolutePath

                        // Attempt to upload to Supabase Storage
                        try {
                            val bytes = avatarFile.readBytes()
                            val uploadRes = supabaseClient.uploadStorage(
                                bucket = "vault-media",
                                path = "avatars/${validUserId}.jpg",
                                fileBytes = bytes,
                                mimeType = "image/jpeg"
                            )
                            uploadRes.onSuccess { remoteUrl ->
                                Log.d("AuthRepo", "Avatar uploaded to Supabase Storage: $remoteUrl")
                            }
                        } catch (e: Exception) {
                            Log.w("AuthRepo", "Supabase storage avatar upload warning: ${e.message}")
                        }
                    }
                } catch (e: Exception) {
                    Log.e("AuthRepo", "Failed to save local avatar: ${e.message}")
                }
            }

            val updated = current.copy(
                userId = validUserId,
                displayName = displayName.trim(),
                status = status.trim(),
                avatarUrl = finalAvatarUrl,
                updatedAt = System.currentTimeMillis()
            )
            sessionDataStore.saveUser(updated)

            // Update in Supabase profiles
            try {
                val profileJson = buildJsonObject {
                    put("display_name", displayName.trim())
                    put("status_message", status.trim())
                    put("avatar_url", finalAvatarUrl)
                }.toString()
                supabaseClient.update("profiles", "id=eq.$validUserId", profileJson)
            } catch (e: Exception) {
                Log.e("AuthRepo", "Supabase profile update error: ${e.message}")
            }

            Result.success(updated)
        } catch (e: Exception) {
            Log.e("AuthRepo", "updateUserProfile error: ${e.message}", e)
            Result.failure(e)
        }
    }
}
