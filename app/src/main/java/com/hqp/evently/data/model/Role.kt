package com.hqp.evently.data.model

enum class Role(val label: String) {
    ADMIN("Administrateur"),
    ORGANIZER("Organisateur"),
    CLIENT("Client");

    companion object {
        fun from(value: String): Role = entries.firstOrNull { it.name == value } ?: CLIENT
    }
}

/** Organizers manage their own events; administrators manage all of them. */
val Role.canOrganize: Boolean get() = this == Role.ADMIN || this == Role.ORGANIZER

enum class EventStatus(val label: String) {
    DRAFT("Brouillon"),
    PUBLISHED("Publié"),
    CANCELLED("Annulé");

    companion object {
        fun from(value: String): EventStatus = entries.firstOrNull { it.name == value } ?: DRAFT
    }
}

enum class BookingStatus(val label: String) {
    CONFIRMED("Confirmée"),
    CANCELLED("Annulée");

    companion object {
        fun from(value: String): BookingStatus = entries.firstOrNull { it.name == value } ?: CANCELLED
    }
}
