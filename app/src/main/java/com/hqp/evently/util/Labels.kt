package com.hqp.evently.util

import java.util.Locale

/** Small French display strings that depend on a number. */
object Labels {
    fun price(amount: Double): String = when {
        amount == 0.0 -> "Gratuit"
        amount % 1.0 == 0.0 -> String.format(Locale.FRENCH, "%.0f\u00A0€", amount)
        else -> String.format(Locale.FRENCH, "%.2f\u00A0€", amount)
    }

    fun spotsLeft(count: Int): String = when (count) {
        0 -> "Complet"
        1 -> "1 place restante"
        else -> "$count places restantes"
    }

    fun count(count: Int, singular: String, plural: String = "${singular}s"): String =
        if (count > 1) "$count $plural" else "$count $singular"

    /** Up to two initials, ignoring repeated spaces. */
    fun initials(fullName: String): String =
        fullName.trim().split(Regex("\\s+")).take(2).joinToString("") { it.take(1) }.uppercase(Locale.FRENCH)
}
