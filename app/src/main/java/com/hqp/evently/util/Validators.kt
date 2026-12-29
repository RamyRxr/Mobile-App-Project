package com.hqp.evently.util

import java.text.SimpleDateFormat
import java.util.Locale

/** Pure validation logic shared by all forms; returns field-keyed error messages. */
object Validators {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private const val DATE_PATTERN = "yyyy-MM-dd HH:mm"

    const val FIELD_NAME = "fullName"
    const val FIELD_EMAIL = "email"
    const val FIELD_PHONE = "phone"
    const val FIELD_PASSWORD = "password"
    const val FIELD_CONFIRM_PASSWORD = "confirmPassword"
    const val FIELD_CURRENT_PASSWORD = "currentPassword"
    const val FIELD_TITLE = "title"
    const val FIELD_DESCRIPTION = "description"
    const val FIELD_CATEGORY = "category"
    const val FIELD_LOCATION = "location"
    const val FIELD_DATE = "eventDate"
    const val FIELD_CAPACITY = "capacity"
    const val FIELD_PRICE = "price"

    fun validateRegistration(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String
    ): Map<String, String> = buildMap {
        putIfError(FIELD_NAME, validateName(fullName))
        putIfError(FIELD_EMAIL, validateEmail(email))
        putIfError(FIELD_PHONE, validatePhone(phone))
        putIfError(FIELD_PASSWORD, validatePassword(password))
        if (confirmPassword != password) put(FIELD_CONFIRM_PASSWORD, "Les mots de passe ne correspondent pas")
    }

    fun validateLogin(email: String, password: String): Map<String, String> = buildMap {
        if (email.isBlank()) put(FIELD_EMAIL, "L'adresse e-mail est obligatoire")
        else if (!isValidEmail(email)) put(FIELD_EMAIL, "Format d'e-mail invalide")
        if (password.isBlank()) put(FIELD_PASSWORD, "Le mot de passe est obligatoire")
    }

    fun validateProfile(fullName: String, email: String, phone: String): Map<String, String> = buildMap {
        putIfError(FIELD_NAME, validateName(fullName))
        putIfError(FIELD_EMAIL, validateEmail(email))
        putIfError(FIELD_PHONE, validatePhone(phone))
    }

    fun validatePasswordChange(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Map<String, String> = buildMap {
        if (currentPassword.isBlank()) put(FIELD_CURRENT_PASSWORD, "Le mot de passe actuel est obligatoire")
        putIfError(FIELD_PASSWORD, validatePassword(newPassword))
        if (confirmPassword != newPassword) put(FIELD_CONFIRM_PASSWORD, "Les mots de passe ne correspondent pas")
        if (newPassword == currentPassword && newPassword.isNotBlank()) {
            put(FIELD_PASSWORD, "Le nouveau mot de passe doit être différent")
        }
    }

    /** Returns validation errors plus the parsed date in milliseconds when valid. */
    fun validateEvent(
        title: String,
        description: String,
        category: String,
        location: String,
        dateText: String,
        capacityText: String,
        priceText: String,
        nowMillis: Long = System.currentTimeMillis()
    ): EventValidation {
        val errors = buildMap {
            putIfError(FIELD_TITLE, validateLength(title, 3, 100, "Le titre"))
            putIfError(FIELD_DESCRIPTION, validateLength(description, 10, 1000, "La description"))
            if (category.isBlank()) put(FIELD_CATEGORY, "La catégorie est obligatoire")
            putIfError(FIELD_LOCATION, validateLength(location, 3, 120, "Le lieu"))

            val parsedDate = parseEventDateTime(dateText)
            when {
                dateText.isBlank() -> put(FIELD_DATE, "La date et l'heure sont obligatoires")
                parsedDate == null -> put(FIELD_DATE, "Format invalide (AAAA-MM-JJ HH:MM)")
                parsedDate <= nowMillis -> put(FIELD_DATE, "La date doit être dans le futur")
            }

            val capacity = capacityText.trim().toIntOrNull()
            when {
                capacityText.isBlank() -> put(FIELD_CAPACITY, "La capacité est obligatoire")
                capacity == null || capacity < 1 || capacity > 10_000 -> {
                    put(FIELD_CAPACITY, "La capacité doit être comprise entre 1 et 10 000")
                }
            }

            val price = priceText.trim().replace(',', '.').toDoubleOrNull()
            when {
                priceText.isBlank() -> put(FIELD_PRICE, "Le prix est obligatoire (0 pour gratuit)")
                price == null || !price.isFinite() || price < 0.0 || price > 100_000.0 -> {
                    put(FIELD_PRICE, "Le prix doit être compris entre 0 et 100 000")
                }
            }
        }
        return EventValidation(errors, parseEventDateTime(dateText), capacityText.trim().toIntOrNull(),
            priceText.trim().replace(',', '.').toDoubleOrNull())
    }

    fun parseEventDateTime(text: String): Long? {
        if (text.isBlank()) return null
        return runCatching {
            SimpleDateFormat(DATE_PATTERN, Locale.US).apply { isLenient = false }
                .parse(text.trim())?.time
        }.getOrNull()
    }

    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

    fun isValidPhone(phone: String): Boolean {
        val digits = phone.filter { it.isDigit() }
        return digits.length in 8..15 && phone.all { it.isDigit() || it in " +-.()/" }
    }

    private fun validateName(name: String): String? = when {
        name.isBlank() -> "Le nom complet est obligatoire"
        name.trim().length < 3 -> "Le nom doit contenir au moins 3 caractères"
        name.trim().length > 80 -> "Le nom ne doit pas dépasser 80 caractères"
        name.count { it.isLetter() } < 2 -> "Le nom doit contenir des lettres"
        else -> null
    }

    private fun validateEmail(email: String): String? = when {
        email.isBlank() -> "L'adresse e-mail est obligatoire"
        !isValidEmail(email) -> "Format d'e-mail invalide"
        email.trim().length > 120 -> "L'adresse e-mail est trop longue"
        else -> null
    }

    private fun validatePhone(phone: String): String? =
        if (phone.isNotBlank() && !isValidPhone(phone)) "Numéro de téléphone invalide" else null

    private fun validatePassword(password: String): String? = when {
        password.isBlank() -> "Le mot de passe est obligatoire"
        password.length < 8 -> "Au moins 8 caractères requis"
        password.length > 72 -> "72 caractères maximum"
        !password.any { it.isLetter() } || !password.any { it.isDigit() } -> {
            "Doit contenir au moins une lettre et un chiffre"
        }
        else -> null
    }

    private fun validateLength(value: String, min: Int, max: Int, label: String): String? = when {
        value.trim().length < min -> "$label doit contenir au moins $min caractères"
        value.trim().length > max -> "$label ne doit pas dépasser $max caractères"
        else -> null
    }

    private fun MutableMap<String, String>.putIfError(key: String, error: String?) {
        if (error != null) put(key, error)
    }

    data class EventValidation(
        val errors: Map<String, String>,
        val dateMillis: Long?,
        val capacity: Int?,
        val price: Double?
    ) {
        val isValid: Boolean get() = errors.isEmpty() && dateMillis != null && capacity != null && price != null
    }
}
