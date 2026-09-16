package com.duochat.app.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.Headers
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * Native lightweight Supabase Client untuk Android DuoChat.
 * Mendukung PostgREST (CRUD, RPC), Storage (Vault Media), dan Realtime broadcast.
 */
class SupabaseClient(
    private val supabaseUrl: String = SupabaseConfig.SUPABASE_URL,
    private val anonKey: String = SupabaseConfig.SUPABASE_ANON_KEY
) {
    private val tag = "SupabaseClient"

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val octetStreamMediaType = "application/octet-stream".toMediaType()

    private var userAuthToken: String? = null

    fun setAuthToken(token: String?) {
        this.userAuthToken = token
    }

    private fun buildHeaders(preferRepresentation: Boolean = false): Headers {
        val builder = Headers.Builder()
            .add("apikey", anonKey)
            .add("Authorization", "Bearer ${userAuthToken ?: anonKey}")
            .add("Accept", "application/json")
        
        if (preferRepresentation) {
            builder.add("Prefer", "return=representation")
        }
        return builder.build()
    }

    // ==========================================
    // PostgREST Database API
    // ==========================================

    suspend fun select(
        table: String,
        filterParams: Map<String, String> = emptyMap()
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val urlBuilder = StringBuilder("$supabaseUrl/rest/v1/$table")
            if (filterParams.isNotEmpty()) {
                urlBuilder.append("?")
                filterParams.entries.forEachIndexed { index, entry ->
                    if (index > 0) urlBuilder.append("&")
                    urlBuilder.append("${entry.key}=${entry.value}")
                }
            }

            val request = Request.Builder()
                .url(urlBuilder.toString())
                .headers(buildHeaders())
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    Result.success(body)
                } else {
                    Log.e(tag, "Supabase select error on $table: HTTP ${response.code} - $body")
                    Result.failure(Exception("Supabase select failed [${response.code}]: $body"))
                }
            }
        } catch (e: Exception) {
            Log.e(tag, "Network exception on select: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun insert(
        table: String,
        jsonPayload: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$supabaseUrl/rest/v1/$table")
                .headers(buildHeaders(preferRepresentation = true))
                .post(jsonPayload.toRequestBody(jsonMediaType))
                .build()

            httpClient.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    Result.success(body)
                } else {
                    Log.e(tag, "Supabase insert error on $table: HTTP ${response.code} - $body")
                    Result.failure(Exception("Supabase insert failed [${response.code}]: $body"))
                }
            }
        } catch (e: Exception) {
            Log.e(tag, "Network exception on insert: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun update(
        table: String,
        filterQuery: String,
        jsonPayload: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "$supabaseUrl/rest/v1/$table?$filterQuery"
            val request = Request.Builder()
                .url(url)
                .headers(buildHeaders(preferRepresentation = true))
                .patch(jsonPayload.toRequestBody(jsonMediaType))
                .build()

            httpClient.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    Result.success(body)
                } else {
                    Log.e(tag, "Supabase update error on $table: HTTP ${response.code} - $body")
                    Result.failure(Exception("Supabase update failed [${response.code}]: $body"))
                }
            }
        } catch (e: Exception) {
            Log.e(tag, "Network exception on update: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun delete(
        table: String,
        filterQuery: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val url = "$supabaseUrl/rest/v1/$table?$filterQuery"
            val request = Request.Builder()
                .url(url)
                .headers(buildHeaders())
                .delete()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    Result.success(Unit)
                } else {
                    val body = response.body?.string() ?: ""
                    Result.failure(Exception("Supabase delete failed [${response.code}]: $body"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun rpc(
        functionName: String,
        paramsJson: String = "{}"
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$supabaseUrl/rest/v1/rpc/$functionName")
                .headers(buildHeaders())
                .post(paramsJson.toRequestBody(jsonMediaType))
                .build()

            httpClient.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    Result.success(body)
                } else {
                    Log.e(tag, "Supabase RPC error on $functionName: HTTP ${response.code} - $body")
                    Result.failure(Exception("Supabase RPC $functionName failed [${response.code}]: $body"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==========================================
    // Supabase Storage API (Encrypted Media Vault)
    // ==========================================

    suspend fun uploadStorage(
        bucket: String,
        path: String,
        fileBytes: ByteArray,
        mimeType: String = "application/octet-stream"
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "$supabaseUrl/storage/v1/object/$bucket/$path"
            val mediaType = mimeType.toMediaType()
            val request = Request.Builder()
                .url(url)
                .headers(buildHeaders())
                .post(fileBytes.toRequestBody(mediaType))
                .build()

            httpClient.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    Result.success("$supabaseUrl/storage/v1/object/public/$bucket/$path")
                } else {
                    Result.failure(Exception("Supabase Storage upload failed [${response.code}]: $body"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getStoragePublicUrl(bucket: String, path: String): String {
        return "$supabaseUrl/storage/v1/object/public/$bucket/$path"
    }
}
