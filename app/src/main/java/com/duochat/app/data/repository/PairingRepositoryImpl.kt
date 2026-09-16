package com.duochat.app.data.repository

import android.util.Log
import com.duochat.app.data.local.SessionDataStore
import com.duochat.app.data.remote.SupabaseClient
import com.duochat.app.domain.model.Pairing
import com.duochat.app.domain.model.PairingStatus
import com.duochat.app.domain.model.User
import com.duochat.app.domain.repository.PairingRepository
import com.duochat.app.domain.repository.PairingResult
import com.duochat.app.util.UuidHelper
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.util.UUID

class PairingRepositoryImpl(
    private val sessionDataStore: SessionDataStore,
    private val supabaseClient: SupabaseClient? = null
) : PairingRepository {

    private val currentPairingFlow = MutableStateFlow<Pairing?>(null)
    private val jsonParser = Json { ignoreUnknownKeys = true }
    private val tag = "PairingRepo"

    override suspend fun generatePairingCode(userId: String): Result<Pairing> {
        return try {
            val validUserId = UuidHelper.toValidUuid(userId)

            // 1. Ensure profile exists in Supabase
            if (supabaseClient != null) {
                val currentUser = sessionDataStore.currentUserFlow.first()
                val profileJson = buildJsonObject {
                    put("id", validUserId)
                    put("email", currentUser?.email ?: "$validUserId@duochat.local")
                    put("display_name", currentUser?.displayName ?: "Kamu")
                    put("avatar_url", currentUser?.avatarUrl ?: "🐱")
                    put("status_message", currentUser?.status ?: "Lagi santai ✨")
                    put("is_online", true)
                }.toString()
                try {
                    supabaseClient.insert("profiles", profileJson)
                } catch (_: Exception) {}

                // Try Supabase RPC generate_pairing_code
                val rpcRes = supabaseClient.rpc(
                    functionName = "generate_pairing_code",
                    paramsJson = buildJsonObject { put("p_user_id", validUserId) }.toString()
                )

                if (rpcRes.isSuccess) {
                    val rpcJson = rpcRes.getOrNull() ?: ""
                    if (rpcJson.isNotBlank() && rpcJson != "null") {
                        val obj = jsonParser.parseToJsonElement(rpcJson).jsonObject
                        val code = obj["code"]?.jsonPrimitive?.content ?: ""
                        val pId = obj["pairing_id"]?.jsonPrimitive?.content ?: UUID.randomUUID().toString()
                        if (code.isNotBlank()) {
                            val pairing = Pairing(
                                pairingId = pId,
                                code = code,
                                creatorUserId = validUserId,
                                status = PairingStatus.ACTIVE,
                                expiresAt = System.currentTimeMillis() + 24 * 60 * 60 * 1000L
                            )
                            currentPairingFlow.value = pairing
                            return Result.success(pairing)
                        }
                    }
                }
            }

            // Fallback generation if RPC returned empty or offline
            val chars = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"
            val sb = StringBuilder("DUO-")
            for (i in 0 until 4) {
                sb.append(chars.random())
            }
            val code = sb.toString()
            val expiresAtMs = System.currentTimeMillis() + 24 * 60 * 60 * 1000L
            val pairing = Pairing(
                pairingId = UUID.randomUUID().toString(),
                code = code,
                creatorUserId = validUserId,
                status = PairingStatus.ACTIVE,
                expiresAt = expiresAtMs
            )
            currentPairingFlow.value = pairing

            supabaseClient?.let { client ->
                val isoExpiry = UuidHelper.formatIsoUtc(expiresAtMs)
                val pairingJson = buildJsonObject {
                    put("code", code)
                    put("creator_user_id", validUserId)
                    put("status", "active")
                    put("expires_at", isoExpiry)
                }.toString()
                client.insert("pairings", pairingJson)
            }

            Result.success(pairing)
        } catch (e: Exception) {
            Log.e(tag, "generatePairingCode error: ${e.message}", e)
            Result.failure(e)
        }
    }

    override fun observePairing(code: String, currentUserId: String): Flow<PairingResult?> = flow {
        val cleanCode = code.trim().uppercase()
        val validUserId = UuidHelper.toValidUuid(currentUserId)
        val conversationId = UuidHelper.conversationIdFromCode(cleanCode)

        while (currentCoroutineContext().isActive) {
            if (supabaseClient != null) {
                try {
                    val selectRes = supabaseClient.select(
                        table = "pairings",
                        filterParams = mapOf(
                            "code" to "eq.$cleanCode",
                            "status" to "eq.paired"
                        )
                    )

                    selectRes.onSuccess { jsonStr ->
                        if (jsonStr.isNotBlank() && jsonStr != "[]") {
                            val arr = jsonParser.parseToJsonElement(jsonStr).jsonArray
                            if (arr.isNotEmpty()) {
                                val pairObj = arr[0].jsonObject
                                val partnerId = pairObj["partner_user_id"]?.jsonPrimitive?.content

                                if (!partnerId.isNullOrBlank() && partnerId != validUserId) {
                                    // Partner claimed the code! Fetch partner profile
                                    var partnerName = "Pasanganmu"
                                    var partnerAvatar = "🐻"
                                    var partnerStatus = "Online di DuoChat 💕"

                                    val profRes = supabaseClient.select("profiles", mapOf("id" to "eq.$partnerId"))
                                    profRes.onSuccess { pJson ->
                                        val pArr = jsonParser.parseToJsonElement(pJson).jsonArray
                                        if (pArr.isNotEmpty()) {
                                            val p = pArr[0].jsonObject
                                            partnerName = p["display_name"]?.jsonPrimitive?.content ?: partnerName
                                            partnerAvatar = p["avatar_url"]?.jsonPrimitive?.content ?: partnerAvatar
                                            partnerStatus = p["status_message"]?.jsonPrimitive?.content ?: partnerStatus
                                        }
                                    }

                                    // Query exact conversation ID created by accept_pairing_code
                                    var actualConversationId = conversationId
                                    try {
                                        val convRes = supabaseClient.select(
                                            table = "conversations",
                                            filterParams = mapOf(
                                                "or" to "(and(user_a_id.eq.$validUserId,user_b_id.eq.$partnerId),and(user_a_id.eq.$partnerId,user_b_id.eq.$validUserId))",
                                                "order" to "created_at.desc",
                                                "limit" to "1"
                                            )
                                        )
                                        convRes.onSuccess { convJson ->
                                            if (convJson.isNotBlank() && convJson != "[]") {
                                                val convArr = jsonParser.parseToJsonElement(convJson).jsonArray
                                                if (convArr.isNotEmpty()) {
                                                    convArr[0].jsonObject["id"]?.jsonPrimitive?.content?.let { id ->
                                                        if (id.isNotBlank()) actualConversationId = id
                                                    }
                                                }
                                            }
                                        }
                                    } catch (e: Exception) {
                                        Log.w(tag, "Failed to query conversations for pairing: ${e.message}")
                                    }

                                    val partnerUser = User(
                                        userId = partnerId,
                                        name = partnerName,
                                        displayName = partnerName,
                                        avatarUrl = partnerAvatar,
                                        status = partnerStatus,
                                        isOnline = true,
                                        lastSeen = System.currentTimeMillis()
                                    )

                                    // Save partner info to current user
                                    val current = sessionDataStore.currentUserFlow.first()
                                    if (current != null) {
                                        val updated = current.copy(
                                            userId = validUserId,
                                            partnerId = partnerId,
                                            partnerDisplayName = partnerName,
                                            partnerAvatarUrl = partnerAvatar,
                                            conversationId = actualConversationId
                                        )
                                        sessionDataStore.saveUser(updated)
                                    }

                                    currentPairingFlow.value = currentPairingFlow.value?.copy(status = PairingStatus.PAIRED)
                                    emit(PairingResult.Success(conversationId = actualConversationId, partnerUser = partnerUser))
                                    return@flow
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.d(tag, "observePairing polling error: ${e.message}")
                }
            }
            delay(2000)
        }
    }

    override suspend fun enterPairingCode(userId: String, code: String): PairingResult {
        val cleanCode = code.trim().uppercase()
        val validUserId = UuidHelper.toValidUuid(userId)

        if (cleanCode.length < 6) {
            return PairingResult.InvalidCode("Kode pairing harus minimal 6 karakter (contoh: DUO-XXXX).")
        }

        if (supabaseClient == null) {
            return PairingResult.Error("Layanan backend tidak terhubung. Periksa koneksi internetmu.")
        }

        try {
            // 1. Ensure our current profile is registered in Supabase
            val currentUser = sessionDataStore.currentUserFlow.first()
            val profileJson = buildJsonObject {
                put("id", validUserId)
                put("email", currentUser?.email ?: "$validUserId@duochat.local")
                put("display_name", currentUser?.displayName ?: "Kamu")
                put("avatar_url", currentUser?.avatarUrl ?: "🐻")
                put("status_message", currentUser?.status ?: "Lagi santai ✨")
                put("is_online", true)
            }.toString()
            try {
                supabaseClient.insert("profiles", profileJson)
            } catch (_: Exception) {}

            // 2. Call transactional Stored Procedure accept_pairing_code
            val rpcParams = buildJsonObject {
                put("p_user_id", validUserId)
                put("p_code", cleanCode)
            }.toString()

            val rpcResult = supabaseClient.rpc("accept_pairing_code", rpcParams)
            if (rpcResult.isSuccess) {
                val jsonStr = rpcResult.getOrNull() ?: ""
                if (jsonStr.isNotBlank() && jsonStr != "null") {
                    val root = jsonParser.parseToJsonElement(jsonStr).jsonObject
                    val success = root["success"]?.jsonPrimitive?.content?.toBooleanStrictOrNull() ?: false
                    if (success) {
                        val conversationId = root["conversation_id"]?.jsonPrimitive?.content 
                            ?: UuidHelper.conversationIdFromCode(cleanCode)
                        val partnerObj = root["partner"]?.jsonObject
                        val partnerId = partnerObj?.get("id")?.jsonPrimitive?.content ?: ""
                        val partnerName = partnerObj?.get("display_name")?.jsonPrimitive?.content ?: "Pasanganmu"
                        val partnerAvatar = partnerObj?.get("avatar_url")?.jsonPrimitive?.content ?: "🐱"
                        val partnerStatus = partnerObj?.get("status")?.jsonPrimitive?.content ?: "Online di DuoChat 💕"

                        val partnerUser = User(
                            userId = partnerId,
                            name = partnerName,
                            displayName = partnerName,
                            avatarUrl = partnerAvatar,
                            status = partnerStatus,
                            isOnline = true,
                            lastSeen = System.currentTimeMillis()
                        )

                        // Update local session DataStore
                        if (currentUser != null) {
                            val updatedUser = currentUser.copy(
                                userId = validUserId,
                                partnerId = partnerId,
                                partnerDisplayName = partnerName,
                                partnerAvatarUrl = partnerAvatar,
                                conversationId = conversationId
                            )
                            sessionDataStore.saveUser(updatedUser)
                        }

                        currentPairingFlow.value = currentPairingFlow.value?.copy(status = PairingStatus.PAIRED)
                        return PairingResult.Success(conversationId = conversationId, partnerUser = partnerUser)
                    } else {
                        // Stored procedure returned success: false with specific error message
                        val errorMsg = root["error"]?.jsonPrimitive?.content ?: ""
                        return when {
                            errorMsg.contains("sendiri", ignoreCase = true) -> 
                                PairingResult.Error("Kamu tidak dapat memasangkan akun dengan kodemu sendiri.")
                            errorMsg.contains("kedaluwarsa", ignoreCase = true) -> 
                                PairingResult.Expired("Kode pairing '$cleanCode' sudah kedaluwarsa. Minta pasanganmu membuat kode baru.")
                            else -> 
                                PairingResult.InvalidCode(errorMsg.ifBlank { "Kode pairing '$cleanCode' tidak valid atau telah digunakan." })
                        }
                    }
                }
            }

            // Fallback / Granular Diagnosis if RPC was not invoked or code failed
            val checkRes = supabaseClient.select("pairings", mapOf("code" to "eq.$cleanCode"))
            var dbStatus: String? = null
            var dbCreator: String? = null
            checkRes.onSuccess { resStr ->
                if (resStr.isNotBlank() && resStr != "[]") {
                    val arr = jsonParser.parseToJsonElement(resStr).jsonArray
                    if (arr.isNotEmpty()) {
                        val p = arr[0].jsonObject
                        dbStatus = p["status"]?.jsonPrimitive?.content
                        dbCreator = p["creator_user_id"]?.jsonPrimitive?.content
                    }
                }
            }

            return when {
                dbCreator == validUserId -> 
                    PairingResult.Error("Kamu tidak dapat memasangkan akun dengan kodemu sendiri.")
                dbStatus == "paired" -> 
                    PairingResult.AlreadyPaired("Kode pairing '$cleanCode' sudah digunakan oleh pasangan lain.")
                dbStatus == "expired" -> 
                    PairingResult.Expired("Kode pairing '$cleanCode' sudah kedaluwarsa. Minta pasanganmu membuat kode baru.")
                dbStatus == null -> 
                    PairingResult.InvalidCode("Kode pairing '$cleanCode' tidak ditemukan. Pastikan pasanganmu membuka layar kode.")
                else -> 
                    PairingResult.Error("Gagal menghubungkan pairing ($dbStatus). Silakan coba lagi.")
            }
        } catch (e: Exception) {
            Log.e(tag, "enterPairingCode error: ${e.message}", e)
            return PairingResult.Error("Gagal menghubungi server: ${e.message ?: "Periksa koneksi internetmu"}")
        }
    }

    override suspend fun checkActivePairing(userId: String): Flow<Pairing?> {
        return currentPairingFlow
    }

    override suspend fun unpair(userId: String): Result<Unit> {
        return try {
            val validUserId = UuidHelper.toValidUuid(userId)
            val currentUser = sessionDataStore.currentUserFlow.first()
            if (currentUser != null) {
                val unpaired = currentUser.copy(
                    partnerId = null,
                    partnerDisplayName = null,
                    partnerAvatarUrl = null,
                    conversationId = null
                )
                sessionDataStore.saveUser(unpaired)
            }

            // Sync unpair to Supabase
            supabaseClient?.let { client ->
                try {
                    client.delete("pairings", "creator_user_id=eq.$validUserId")
                    client.delete("pairings", "partner_user_id=eq.$validUserId")
                } catch (_: Exception) {}
            }

            currentPairingFlow.value = null
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
