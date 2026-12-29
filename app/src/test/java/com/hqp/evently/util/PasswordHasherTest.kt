package com.hqp.evently.util

import com.hqp.evently.data.db.DatabaseContract.DemoAccounts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun `hashes same password with different salts`() {
        val first = PasswordHasher.hash("Secret123!")
        val second = PasswordHasher.hash("Secret123!")
        assertNotEquals(first.value, second.value)
        assertNotEquals(first.salt, second.salt)
        assertTrue(PasswordHasher.verify("Secret123!", first.value, first.salt))
        assertTrue(PasswordHasher.verify("Secret123!", second.value, second.salt))
    }

    @Test
    fun `rejects wrong password`() {
        val hash = PasswordHasher.hash("Secret123!")
        assertFalse(PasswordHasher.verify("WrongPass1!", hash.value, hash.salt))
        assertFalse(PasswordHasher.verify("secret123!", hash.value, hash.salt))
    }

    @Test
    fun `handles malformed stored hash gracefully`() {
        assertFalse(PasswordHasher.verify("Secret123!", "not-base64!!!", "also-not-base64"))
    }

    @Test
    fun `verifies seeded demo account hashes`() {
        assertTrue(PasswordHasher.verify(DemoAccounts.ADMIN_PASSWORD, DemoAccounts.ADMIN_HASH, DemoAccounts.ADMIN_SALT))
        assertTrue(PasswordHasher.verify(DemoAccounts.ORGANIZER_PASSWORD, DemoAccounts.ORGANIZER_HASH, DemoAccounts.ORGANIZER_SALT))
        assertTrue(PasswordHasher.verify(DemoAccounts.CLIENT_PASSWORD, DemoAccounts.CLIENT_HASH, DemoAccounts.CLIENT_SALT))
        assertEquals(32, java.util.Base64.getDecoder().decode(DemoAccounts.CLIENT_HASH).size)
    }
}
