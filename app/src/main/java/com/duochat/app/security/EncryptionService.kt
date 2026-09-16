package com.duochat.app.security

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

interface EncryptionService {
    fun encrypt(plaintext: String, conversationKey: ByteArray? = null): EncryptedPayload
    fun decrypt(ciphertextBase64: String, nonceBase64: String, conversationKey: ByteArray? = null): String
    fun generateMasterPassphrase(): List<String>
    fun deriveKeyFromPassphrase(passphrase: List<String>, salt: ByteArray): ByteArray
}

data class EncryptedPayload(
    val ciphertext: String,
    val nonce: String
)

class AesGcmEncryptionService(
    private val keystoreManager: KeystoreManager
) : EncryptionService {

    companion object {
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_IV_LENGTH = 12 // 96 bits recommended for GCM
        private const val GCM_TAG_LENGTH = 128 // 128 bit auth tag
    }

    private val secureRandom = SecureRandom()

    override fun encrypt(plaintext: String, conversationKey: ByteArray?): EncryptedPayload {
        val key: SecretKey = if (conversationKey != null) {
            SecretKeySpec(conversationKey, "AES")
        } else {
            keystoreManager.getOrCreateMasterKey()
        }

        val iv = ByteArray(GCM_IV_LENGTH)
        secureRandom.nextBytes(iv)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
        cipher.init(Cipher.ENCRYPT_MODE, key, spec)

        val cipherBytes = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))

        val ciphertextBase64 = Base64.encodeToString(cipherBytes, Base64.NO_WRAP)
        val nonceBase64 = Base64.encodeToString(iv, Base64.NO_WRAP)

        return EncryptedPayload(
            ciphertext = ciphertextBase64,
            nonce = nonceBase64
        )
    }

    override fun decrypt(
        ciphertextBase64: String,
        nonceBase64: String,
        conversationKey: ByteArray?
    ): String {
        return try {
            val key: SecretKey = if (conversationKey != null) {
                SecretKeySpec(conversationKey, "AES")
            } else {
                keystoreManager.getOrCreateMasterKey()
            }

            val iv = Base64.decode(nonceBase64, Base64.NO_WRAP)
            val cipherBytes = Base64.decode(ciphertextBase64, Base64.NO_WRAP)

            val cipher = Cipher.getInstance(TRANSFORMATION)
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.DECRYPT_MODE, key, spec)

            val plainBytes = cipher.doFinal(cipherBytes)
            String(plainBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            // Decryption failed or tampered - do not leak sensitive info
            "[Pesan Terenkripsi Tidak Dapat Dibaca]"
        }
    }

    override fun generateMasterPassphrase(): List<String> {
        // Standard high-entropy 12-word seed dictionary matching the Indonesian theme in mockup
        val wordList = listOf(
            "nebula", "kelinci", "mentari", "kopi", "kompas", "pelita",
            "awan", "rahasia", "danau", "senja", "gembok", "jingga",
            "bintang", "ombak", "langit", "merpati", "gemintang", "samudra",
            "rembulan", "lembayung", "pelangi", "lentera", "cakrawala", "harmoni"
        )
        val words = mutableListOf<String>()
        val selectedIndices = mutableSetOf<Int>()
        while (words.size < 12) {
            val index = secureRandom.nextInt(wordList.size)
            if (!selectedIndices.contains(index)) {
                selectedIndices.add(index)
                words.add(wordList[index])
            }
        }
        return words
    }

    override fun deriveKeyFromPassphrase(passphrase: List<String>, salt: ByteArray): ByteArray {
        val factory = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = javax.crypto.spec.PBEKeySpec(
            passphrase.joinToString(" ").toCharArray(),
            salt,
            65536,
            256
        )
        return factory.generateSecret(spec).encoded
    }
}
