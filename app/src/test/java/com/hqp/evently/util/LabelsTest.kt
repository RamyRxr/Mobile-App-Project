package com.hqp.evently.util

import org.junit.Assert.assertEquals
import org.junit.Test

class LabelsTest {
    @Test
    fun `price is free, whole or with cents`() {
        assertEquals("Gratuit", Labels.price(0.0))
        assertEquals("150\u00A0€", Labels.price(150.0))
        assertEquals("99,50\u00A0€", Labels.price(99.5))
    }

    @Test
    fun `remaining places agree in number`() {
        assertEquals("Complet", Labels.spotsLeft(0))
        assertEquals("1 place restante", Labels.spotsLeft(1))
        assertEquals("2 places restantes", Labels.spotsLeft(2))
        assertEquals("0 résultat", Labels.count(0, "résultat"))
        assertEquals("3 résultats", Labels.count(3, "résultat"))
    }

    @Test
    fun `initials ignore extra spaces`() {
        assertEquals("KB", Labels.initials("  karim   Bennani Alaoui"))
        assertEquals("R", Labels.initials("Rey"))
    }
}
