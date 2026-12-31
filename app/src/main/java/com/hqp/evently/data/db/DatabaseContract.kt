package com.hqp.evently.data.db

object DatabaseContract {
    const val DATABASE_NAME = "evently.db"
    const val DATABASE_VERSION = 1

    object UserTable {
        const val NAME = "users"
        const val ID = "id"
        const val FULL_NAME = "full_name"
        const val EMAIL = "email"
        const val PHONE = "phone"
        const val PASSWORD_HASH = "password_hash"
        const val PASSWORD_SALT = "password_salt"
        const val ROLE = "role"
        const val CREATED_AT = "created_at"
    }

    object EventTable {
        const val NAME = "events"
        const val ID = "id"
        const val TITLE = "title"
        const val DESCRIPTION = "description"
        const val CATEGORY = "category"
        const val LOCATION = "location"
        const val EVENT_DATE = "event_date"
        const val CAPACITY = "capacity"
        const val PRICE = "price"
        const val STATUS = "status"
        const val ORGANIZER_ID = "organizer_id"
        const val CREATED_AT = "created_at"
        const val UPDATED_AT = "updated_at"
    }

    object BookingTable {
        const val NAME = "bookings"
        const val ID = "id"
        const val EVENT_ID = "event_id"
        const val USER_ID = "user_id"
        const val STATUS = "status"
        const val BOOKED_AT = "booked_at"
    }

    /** Demo accounts use PBKDF2WithHmacSHA256 (210 000 iterations, 256-bit key). */
    object DemoAccounts {
        const val ADMIN_EMAIL = "admin@eventpass.app"
        const val ADMIN_PASSWORD = "Admin123!"
        const val ADMIN_HASH = "9a8v9X1Fc21izYj3IbTQS2wBfeYOKg5iMHtk1fOrzas="
        const val ADMIN_SALT = "c2FsdC1hZG1pbi1ldmVudGx5"

        const val ORGANIZER_EMAIL = "organizer@eventpass.app"
        const val ORGANIZER_PASSWORD = "Organizer123!"
        const val ORGANIZER_HASH = "Z22qGS1OQuCLzDaakjgowJ593Mic4h4ZhH8BptYtCE4="
        const val ORGANIZER_SALT = "c2FsdC1vcmdhbml6ZXItZXZlbnRseQ=="

        const val CLIENT_EMAIL = "client@eventpass.app"
        const val CLIENT_PASSWORD = "Client123!"
        const val CLIENT_HASH = "KtphA6ljYyJpsz1OpClbgI7e5AAkeWtGrKOnRSpUgmI="
        const val CLIENT_SALT = "c2FsdC1jbGllbnQtZXZlbnRseQ=="
    }

    val CATEGORIES = listOf(
        "Conférence",
        "Atelier",
        "Concert",
        "Sport",
        "Exposition",
        "Gastronomie"
    )
}
