package com.duochat.app.util

import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

object UuidHelper {

    /**
     * Memastikan string ID selalu merupakan UUID yang valid untuk PostgreSQL/Supabase.
     * Jika string sudah merupakan UUID, dikembalikan langsung.
     * Jika berupa format lama (misal "usr_xxx" atau "conv_xxx"), diubah secara deterministik menjadi UUID valid.
     */
    fun toValidUuid(raw: String?): String {
        if (raw.isNullOrBlank()) {
            return UUID.randomUUID().toString()
        }
        return try {
            UUID.fromString(raw).toString()
        } catch (_: Exception) {
            UUID.nameUUIDFromBytes(raw.toByteArray(StandardCharsets.UTF_8)).toString()
        }
    }

    /**
     * Menghasilkan conversationId (UUID) yang identik untuk kedua perangkat berdasarkan kode pairing.
     */
    fun conversationIdFromCode(code: String): String {
        val clean = code.trim().uppercase()
        return UUID.nameUUIDFromBytes("duochat_conversation_$clean".toByteArray(StandardCharsets.UTF_8)).toString()
    }

    /**
     * Menghasilkan format timestamp ISO 8601 UTC yang valid untuk PostgreSQL TIMESTAMPTZ di Supabase.
     */
    fun formatIsoUtc(timestampMs: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(timestampMs))
    }
}
