package com.example.data

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Contract for secure admin credential verification.
 * Designed so a Firebase Auth + Firestore `admins/{uid}` implementation can drop in cleanly
 * when Firebase is provisioned for the project.
 */
interface AdminAuthRepository {
    fun isAdminConfigured(): Boolean
    fun getAuthorizedAdminEmail(): String
    fun configureInitialAdmin(email: String, passcode: String): Result<String>
    fun verifyAdminCredentials(email: String, passcode: String): Result<String>
    fun updateAdminPasscode(currentPasscode: String, newPasscode: String): Result<Unit>
}

class LocalSecureAdminAuthRepository(
    context: Context
) : AdminAuthRepository {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val secureRandom = SecureRandom()

    override fun isAdminConfigured(): Boolean {
        val email = prefs.getString(KEY_ADMIN_EMAIL, null)
        val salt = prefs.getString(KEY_PASSCODE_SALT, null)
        val hash = prefs.getString(KEY_PASSCODE_HASH, null)
        return !email.isNullOrBlank() && !salt.isNullOrBlank() && !hash.isNullOrBlank()
    }

    override fun getAuthorizedAdminEmail(): String =
        prefs.getString(KEY_ADMIN_EMAIL, "")?.trim().orEmpty()

    override fun configureInitialAdmin(email: String, passcode: String): Result<String> {
        if (isAdminConfigured()) {
            return Result.failure(IllegalStateException("Admin credentials are already configured."))
        }
        val normalizedEmail = email.trim().lowercase()
        if (!isValidEmail(normalizedEmail)) {
            return Result.failure(IllegalArgumentException("Enter a valid authorized admin email."))
        }
        if (normalizedEmail !in OWNER_EMAILS) {
            return Result.failure(
                SecurityException("Access Denied: Only the app owner can claim Admin Console access.")
            )
        }
        if (passcode.length < MIN_PASSCODE_LENGTH) {
            return Result.failure(IllegalArgumentException("Passcode must be at least $MIN_PASSCODE_LENGTH characters."))
        }

        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val hash = deriveKey(passcode.toCharArray(), salt)

        prefs.edit()
            .putString(KEY_ADMIN_EMAIL, normalizedEmail)
            .putString(KEY_PASSCODE_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_PASSCODE_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            .apply()

        return Result.success(normalizedEmail)
    }

    override fun verifyAdminCredentials(email: String, passcode: String): Result<String> {
        if (!isAdminConfigured()) {
            return Result.failure(IllegalStateException("Admin security is not set up yet."))
        }
        val storedEmail = getAuthorizedAdminEmail()
        val saltB64 = prefs.getString(KEY_PASSCODE_SALT, null)
        val hashB64 = prefs.getString(KEY_PASSCODE_HASH, null)
        if (storedEmail.isBlank() || saltB64.isNullOrBlank() || hashB64.isNullOrBlank()) {
            return Result.failure(IllegalStateException("Admin security record missing."))
        }

        val normalizedInputEmail = email.trim().lowercase()
        val emailMatches = MessageDigest.isEqual(
            normalizedInputEmail.toByteArray(Charsets.UTF_8),
            storedEmail.toByteArray(Charsets.UTF_8)
        )

        val salt = Base64.decode(saltB64, Base64.NO_WRAP)
        val expectedHash = Base64.decode(hashB64, Base64.NO_WRAP)
        val candidateHash = deriveKey(passcode.toCharArray(), salt)
        val passcodeMatches = MessageDigest.isEqual(candidateHash, expectedHash)

        return if (emailMatches && passcodeMatches) {
            Result.success(storedEmail)
        } else {
            Result.failure(SecurityException("Invalid authorized admin email or passcode."))
        }
    }

    override fun updateAdminPasscode(currentPasscode: String, newPasscode: String): Result<Unit> {
        val currentEmail = getAuthorizedAdminEmail()
        val verifyResult = verifyAdminCredentials(currentEmail, currentPasscode)
        if (verifyResult.isFailure) {
            return Result.failure(SecurityException("Current passcode is incorrect."))
        }
        if (newPasscode.length < MIN_PASSCODE_LENGTH) {
            return Result.failure(IllegalArgumentException("New passcode must be at least $MIN_PASSCODE_LENGTH characters."))
        }

        val newSalt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val newHash = deriveKey(newPasscode.toCharArray(), newSalt)

        prefs.edit()
            .putString(KEY_PASSCODE_SALT, Base64.encodeToString(newSalt, Base64.NO_WRAP))
            .putString(KEY_PASSCODE_HASH, Base64.encodeToString(newHash, Base64.NO_WRAP))
            .apply()

        return Result.success(Unit)
    }

    private fun deriveKey(passcode: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(passcode, salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val factory = try {
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            } catch (_: NoSuchAlgorithmException) {
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
            }
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return email.contains("@") && email.contains(".") && email.length >= 6 && !email.contains(" ")
    }

    private companion object {
        val OWNER_EMAILS = setOf("sanjaymandi290@gmail.com", "tudukartik913@gmail.com")
        const val PREFS_NAME = "sanjay_esports_admin_vault"
        const val KEY_ADMIN_EMAIL = "authorized_admin_email"
        const val KEY_PASSCODE_SALT = "admin_passcode_salt"
        const val KEY_PASSCODE_HASH = "admin_passcode_hash"
        const val PBKDF2_ITERATIONS = 120_000
        const val KEY_LENGTH_BITS = 256
        const val SALT_BYTES = 16
        const val MIN_PASSCODE_LENGTH = 8
    }
}
