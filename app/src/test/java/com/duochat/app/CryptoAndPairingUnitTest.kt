package com.duochat.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec

class CryptoAndPairingUnitTest {

    @Test
    fun testAesGcmEncryptionAndDecryption() {
        // Generate 256-bit AES key
        val keyGen = KeyGenerator.getInstance("AES")
        keyGen.init(256)
        val secretKey = keyGen.generateKey()

        val plaintext = "Halo sayang! Ini pesan rahasia kita ❤️"
        val secureRandom = SecureRandom()
        val iv = ByteArray(12)
        secureRandom.nextBytes(iv)

        // Encrypt with AES-GCM
        val cipherEncrypt = Cipher.getInstance("AES/GCM/NoPadding")
        val spec = GCMParameterSpec(128, iv)
        cipherEncrypt.init(Cipher.ENCRYPT_MODE, secretKey, spec)
        val cipherBytes = cipherEncrypt.doFinal(plaintext.toByteArray(Charsets.UTF_8))

        // Decrypt
        val cipherDecrypt = Cipher.getInstance("AES/GCM/NoPadding")
        cipherDecrypt.init(Cipher.DECRYPT_MODE, secretKey, spec)
        val decryptedBytes = cipherDecrypt.doFinal(cipherBytes)
        val decryptedText = String(decryptedBytes, Charsets.UTF_8)

        assertEquals(plaintext, decryptedText)
    }

    @Test
    fun testPairingCodeFormat() {
        val chars = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"
        val sb = StringBuilder("DUO-")
        for (i in 0 until 4) {
            sb.append(chars.random())
        }
        val code = sb.toString()

        assertTrue(code.startsWith("DUO-"))
        assertEquals(8, code.length)
        assertTrue(code.matches(Regex("^DUO-[2-9A-Z]{4}$")))
    }

    @Test
    fun testEntropyPassphraseGeneration() {
        val wordList = listOf(
            "nebula", "kelinci", "mentari", "kopi", "kompas", "pelita",
            "awan", "rahasia", "danau", "senja", "gembok", "jingga",
            "bintang", "ombak", "langit", "merpati", "gemintang", "samudra",
            "rembulan", "lembayung", "pelangi", "lentera", "cakrawala", "harmoni"
        )
        val secureRandom = SecureRandom()
        val words = mutableListOf<String>()
        val selectedIndices = mutableSetOf<Int>()
        while (words.size < 12) {
            val index = secureRandom.nextInt(wordList.size)
            if (!selectedIndices.contains(index)) {
                selectedIndices.add(index)
                words.add(wordList[index])
            }
        }

        assertEquals(12, words.size)
        assertEquals(12, words.toSet().size) // All 12 words unique
    }
}
