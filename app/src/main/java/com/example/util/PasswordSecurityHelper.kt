package com.example.util

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordSecurityHelper {
    private const val PBKDF2_ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16
    private val secureRandom = SecureRandom()

    fun generateSaltHex(): String {
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        return bytesToHex(salt)
    }

    fun hashPasswordHex(password: String, saltHex: String): String {
        val salt = hexToBytes(saltHex)
        val chars = password.toCharArray()
        val spec = PBEKeySpec(chars, salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val factory = try {
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            } catch (_: NoSuchAlgorithmException) {
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
            }
            bytesToHex(factory.generateSecret(spec).encoded)
        } finally {
            spec.clearPassword()
            chars.fill('\u0000')
        }
    }

    fun verifyPassword(password: String, saltHex: String, expectedHashHex: String): Boolean {
        if (saltHex.isBlank() || expectedHashHex.isBlank()) return false
        val candidate = hashPasswordHex(password, saltHex)
        return MessageDigest.isEqual(
            candidate.toByteArray(Charsets.UTF_8),
            expectedHashHex.toByteArray(Charsets.UTF_8)
        )
    }

    fun generateSixDigitOtp(): String {
        val code = 100_000 + secureRandom.nextInt(900_000)
        return code.toString()
    }

    fun generateReferralCode(): String {
        val chars = CharArray(5) {
            REFERRAL_ALPHABET[secureRandom.nextInt(REFERRAL_ALPHABET.length)]
        }
        return "SNJ" + String(chars)
    }

    private fun bytesToHex(bytes: ByteArray): String =
        bytes.joinToString(separator = "") { b -> "%02x".format(b) }

    private fun hexToBytes(hex: String): ByteArray {
        val clean = hex.trim()
        if (clean.length % 2 != 0) return ByteArray(0)
        return ByteArray(clean.length / 2) { i ->
            clean.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
    }

    private const val REFERRAL_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
}
