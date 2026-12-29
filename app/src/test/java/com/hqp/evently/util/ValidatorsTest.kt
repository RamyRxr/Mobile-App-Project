package com.hqp.evently.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ValidatorsTest {

    private val now = 1_800_000_000_000L // fixed reference timestamp (2027-01-15)
    private val futureDate = "2027-06-20 18:30"

    @Test
    fun `registration accepts valid data`() {
        val errors = Validators.validateRegistration(
            "Nadia Idrissi", "nadia@example.com", "+212 612 345 678", "Secret123!", "Secret123!"
        )
        assertTrue(errors.isEmpty())
    }

    @Test
    fun `registration reports every invalid field`() {
        val errors = Validators.validateRegistration("A", "bad-email", "12", "short", "other")
        assertEquals(
            setOf(
                Validators.FIELD_NAME, Validators.FIELD_EMAIL, Validators.FIELD_PHONE,
                Validators.FIELD_PASSWORD, Validators.FIELD_CONFIRM_PASSWORD
            ),
            errors.keys
        )
    }

    @Test
    fun `password requires letter and digit`() {
        assertTrue(Validators.validateRegistration("Sara Amrani", "sara@example.com", "", "abcdefgh", "abcdefgh")
            .containsKey(Validators.FIELD_PASSWORD))
        assertTrue(Validators.validateRegistration("Sara Amrani", "sara@example.com", "", "12345678", "12345678")
            .containsKey(Validators.FIELD_PASSWORD))
        assertFalse(Validators.validateRegistration("Sara Amrani", "sara@example.com", "", "abc12345", "abc12345")
            .containsKey(Validators.FIELD_PASSWORD))
    }

    @Test
    fun `phone is optional and validates digit count`() {
        assertTrue(Validators.validateRegistration("Sara Amrani", "sara@example.com", "", "abc12345", "abc12345").isEmpty())
        assertTrue(Validators.isValidPhone("+212 612-345-678"))
        assertFalse(Validators.isValidPhone("12345"))
        assertFalse(Validators.isValidPhone("+212 abcdefgh"))
    }

    @Test
    fun `login requires email format and password`() {
        assertEquals(2, Validators.validateLogin("", "").size)
        assertEquals(Validators.FIELD_EMAIL, Validators.validateLogin("wrong", "Secret123!").keys.first())
    }

    @Test
    fun `profile validation rejects blank name and bad email`() {
        val errors = Validators.validateProfile("  ", "bad@", "+212 600000000")
        assertEquals(setOf(Validators.FIELD_NAME, Validators.FIELD_EMAIL), errors.keys)
    }

    @Test
    fun `password change rejects mismatched or identical passwords`() {
        val mismatch = Validators.validatePasswordChange("OldPass1!", "NewPass2!", "OtherPass3!")
        assertTrue(mismatch.containsKey(Validators.FIELD_CONFIRM_PASSWORD))
        val same = Validators.validatePasswordChange("SamePass1!", "SamePass1!", "SamePass1!")
        assertTrue(same.containsKey(Validators.FIELD_PASSWORD))
        assertTrue(Validators.validatePasswordChange("OldPass1!", "NewPass2!", "NewPass2!").isEmpty())
    }

    @Test
    fun `parseEventDateTime parses strict format only`() {
        val parsed = Validators.parseEventDateTime(futureDate)
        assertNotNull(parsed)
        val calendar = Calendar.getInstance().apply { timeInMillis = parsed!! }
        assertEquals(2027, calendar.get(Calendar.YEAR))
        assertEquals(Calendar.JUNE, calendar.get(Calendar.MONTH))
        assertEquals(20, calendar.get(Calendar.DAY_OF_MONTH))
        assertEquals(18, calendar.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, calendar.get(Calendar.MINUTE))
        assertNull(Validators.parseEventDateTime("2027-13-45 99:99"))
        assertNull(Validators.parseEventDateTime("20/06/2027 18:30"))
        assertNull(Validators.parseEventDateTime(""))
    }

    @Test
    fun `event validation accepts valid event`() {
        val result = Validators.validateEvent(
            "Sommet Innovation", "Une conférence sur l'innovation et la technologie.",
            "Conférence", "Rabat", futureDate, "120", "0", now
        )
        assertTrue(result.isValid)
        assertEquals(120, result.capacity)
        assertEquals(0.0, result.price!!, 0.0)
    }

    @Test
    fun `event validation rejects past dates, bad capacity and negative price`() {
        val result = Validators.validateEvent(
            "Sommet Innovation", "Une conférence sur l'innovation et la technologie.",
            "Conférence", "Rabat", "2026-01-01 10:00", "0", "-5", now
        )
        assertEquals(
            setOf(Validators.FIELD_DATE, Validators.FIELD_CAPACITY, Validators.FIELD_PRICE),
            result.errors.keys
        )
        assertFalse(result.isValid)
    }

    @Test
    fun `event validation rejects non-finite prices`() {
        listOf("NaN", "Infinity", "-Infinity").forEach { price ->
            val result = Validators.validateEvent(
                "Atelier Design", "Session pratique sur les interfaces mobiles.",
                "Atelier", "Casablanca", futureDate, "30", price, now
            )
            assertTrue(result.errors.containsKey(Validators.FIELD_PRICE))
            assertFalse(result.isValid)
        }
    }

    @Test
    fun `event validation allows comma decimal separator and free events`() {
        val result = Validators.validateEvent(
            "Atelier Design", "Session pratique sur les interfaces mobiles.",
            "Atelier", "Casablanca", futureDate, "30", "150,50", now
        )
        assertTrue(result.isValid)
        assertEquals(150.5, result.price!!, 0.001)
    }
}
