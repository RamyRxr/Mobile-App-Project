package com.hqp.evently.util

import java.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * PBKDF2 password hashing with a unique random salt per account.
 * Passwords are never stored in plain text.
 */
object PasswordHasher {
    private const val ITERATIONS = 210_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_LENGTH_BYTES = 16
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"

    private val secureRandom = SecureRandom()

    data class Hash(val value: String, val salt: String)

    fun hash(password: String): Hash {
        val saltBytes = ByteArray(SALT_LENGTH_BYTES).also { secureRandom.nextBytes(it) }
        val hashBytes = pbkdf2(password.toCharArray(), saltBytes)
        return Hash(
            value = Base64.getEncoder().encodeToString(hashBytes),
            salt = Base64.getEncoder().encodeToString(saltBytes)
        )
    }

    fun verify(password: String, expectedHash: String, encodedSalt: String): Boolean {
        return runCatching {
            val saltBytes = Base64.getDecoder().decode(encodedSalt)
            val expectedBytes = Base64.getDecoder().decode(expectedHash)
            val actualBytes = pbkdf2(password.toCharArray(), saltBytes)
            MessageDigest.isEqual(expectedBytes, actualBytes)
        }.getOrDefault(false)
    }

    private fun pbkdf2(password: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
