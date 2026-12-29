package com.hqp.evently.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.hqp.evently.data.db.DatabaseContract.BookingTable
import com.hqp.evently.data.db.DatabaseContract.EventTable
import com.hqp.evently.data.db.DatabaseContract.UserTable
import java.util.Calendar

class EventlyDbHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DatabaseContract.DATABASE_NAME,
    null,
    DatabaseContract.DATABASE_VERSION
) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_USERS)
        db.execSQL(CREATE_EVENTS)
        db.execSQL(CREATE_BOOKINGS)
        CREATE_INDEXES.forEach(db::execSQL)
        seedDemoData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Baseline version: recreate schema when upgrading. Future releases should
        // use ALTER TABLE migrations to preserve user data.
        db.execSQL("DROP TABLE IF EXISTS ${BookingTable.NAME}")
        db.execSQL("DROP TABLE IF EXISTS ${EventTable.NAME}")
        db.execSQL("DROP TABLE IF EXISTS ${UserTable.NAME}")
        onCreate(db)
    }

    private fun seedDemoData(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            insertUser(db, 1, "Salma Benali", DatabaseContract.DemoAccounts.ADMIN_EMAIL, "+212 600 00 00 01",
                DatabaseContract.DemoAccounts.ADMIN_HASH, DatabaseContract.DemoAccounts.ADMIN_SALT, "ADMIN", now)
            insertUser(db, 2, "Youssef Amrani", DatabaseContract.DemoAccounts.ORGANIZER_EMAIL, "+212 600 00 00 02",
                DatabaseContract.DemoAccounts.ORGANIZER_HASH, DatabaseContract.DemoAccounts.ORGANIZER_SALT, "ORGANIZER", now)
            insertUser(db, 3, "Nadia Idrissi", DatabaseContract.DemoAccounts.CLIENT_EMAIL, "+212 600 00 00 03",
                DatabaseContract.DemoAccounts.CLIENT_HASH, DatabaseContract.DemoAccounts.CLIENT_SALT, "CLIENT", now)

            insertEvent(db, 1, "Sommet Innovation & IA", "Conférence sur l'intelligence artificielle appliquée aux entreprises, avec des intervenants internationaux.",
                "Conférence", "Rabat — Palais des Congrès", futureMillis(3, 9, 0), 120, 0.0, "PUBLISHED", 2, now)
            insertEvent(db, 2, "Atelier Design d'Interfaces", "Session pratique sur les principes de design mobile, la typographie et les micro-interactions.",
                "Atelier", "Casablanca — Tech Hub", futureMillis(7, 14, 0), 30, 150.0, "PUBLISHED", 2, now)
            insertEvent(db, 3, "Nuit Jazz au Théâtre", "Concert acoustique avec le quartet Atlas et des invités surprises.",
                "Concert", "Marrakech — Théâtre Municipal", futureMillis(12, 20, 0), 200, 220.0, "PUBLISHED", 2, now)
            insertEvent(db, 4, "Marathon Urbain 10 km", "Course ouverte à tous les niveaux avec parcours dans le centre-ville et retrait de dossard.",
                "Sport", "Tanger — Corniche", futureMillis(18, 8, 30), 300, 50.0, "PUBLISHED", 1, now)
            insertEvent(db, 5, "Exposition Art Contemporain", "Découverte d'œuvres d'artistes marocains et internationaux, avec visites guidées.",
                "Exposition", "Fès — Galerie Al Andalus", futureMillis(25, 11, 0), 80, 40.0, "DRAFT", 2, now)
            insertEvent(db, 6, "Dégustation Cuisine Méditerranéenne", "Soirée gastronomique animée par trois chefs et accords mets-vins.",
                "Gastronomie", "Agadir — Marina", futureMillis(35, 19, 0), 60, 320.0, "CANCELLED", 1, now)

            insertBooking(db, 1, 1, 3, now)
            insertBooking(db, 2, 2, 3, now)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun insertUser(
        db: SQLiteDatabase, id: Long, name: String, email: String, phone: String,
        hash: String, salt: String, role: String, createdAt: Long
    ) {
        db.execSQL(
            "INSERT INTO ${UserTable.NAME} (${UserTable.ID}, ${UserTable.FULL_NAME}, ${UserTable.EMAIL}, " +
                "${UserTable.PHONE}, ${UserTable.PASSWORD_HASH}, ${UserTable.PASSWORD_SALT}, " +
                "${UserTable.ROLE}, ${UserTable.CREATED_AT}) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
            arrayOf(id, name, email, phone, hash, salt, role, createdAt)
        )
    }

    private fun insertEvent(
        db: SQLiteDatabase, id: Long, title: String, description: String, category: String,
        location: String, dateMillis: Long, capacity: Int, price: Double, status: String,
        organizerId: Long, now: Long
    ) {
        db.execSQL(
            "INSERT INTO ${EventTable.NAME} (${EventTable.ID}, ${EventTable.TITLE}, ${EventTable.DESCRIPTION}, " +
                "${EventTable.CATEGORY}, ${EventTable.LOCATION}, ${EventTable.EVENT_DATE}, ${EventTable.CAPACITY}, " +
                "${EventTable.PRICE}, ${EventTable.STATUS}, ${EventTable.ORGANIZER_ID}, " +
                "${EventTable.CREATED_AT}, ${EventTable.UPDATED_AT}) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            arrayOf(id, title, description, category, location, dateMillis, capacity, price, status, organizerId, now, now)
        )
    }

    private fun insertBooking(db: SQLiteDatabase, id: Long, eventId: Long, userId: Long, bookedAt: Long) {
        db.execSQL(
            "INSERT INTO ${BookingTable.NAME} (${BookingTable.ID}, ${BookingTable.EVENT_ID}, " +
                "${BookingTable.USER_ID}, ${BookingTable.STATUS}, ${BookingTable.BOOKED_AT}) VALUES (?, ?, ?, ?, ?)",
            arrayOf(id, eventId, userId, "CONFIRMED", bookedAt)
        )
    }

    private fun futureMillis(daysAhead: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, daysAhead)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    companion object {
        private const val CREATE_USERS = """
            CREATE TABLE ${UserTable.NAME} (
                ${UserTable.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${UserTable.FULL_NAME} TEXT NOT NULL,
                ${UserTable.EMAIL} TEXT NOT NULL UNIQUE COLLATE NOCASE,
                ${UserTable.PHONE} TEXT NOT NULL DEFAULT '',
                ${UserTable.PASSWORD_HASH} TEXT NOT NULL,
                ${UserTable.PASSWORD_SALT} TEXT NOT NULL,
                ${UserTable.ROLE} TEXT NOT NULL CHECK(${UserTable.ROLE} IN ('ADMIN','ORGANIZER','CLIENT')),
                ${UserTable.CREATED_AT} INTEGER NOT NULL
            )
        """

        private const val CREATE_EVENTS = """
            CREATE TABLE ${EventTable.NAME} (
                ${EventTable.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${EventTable.TITLE} TEXT NOT NULL,
                ${EventTable.DESCRIPTION} TEXT NOT NULL,
                ${EventTable.CATEGORY} TEXT NOT NULL,
                ${EventTable.LOCATION} TEXT NOT NULL,
                ${EventTable.EVENT_DATE} INTEGER NOT NULL,
                ${EventTable.CAPACITY} INTEGER NOT NULL CHECK(${EventTable.CAPACITY} > 0),
                ${EventTable.PRICE} REAL NOT NULL CHECK(${EventTable.PRICE} >= 0),
                ${EventTable.STATUS} TEXT NOT NULL CHECK(${EventTable.STATUS} IN ('DRAFT','PUBLISHED','CANCELLED')),
                ${EventTable.ORGANIZER_ID} INTEGER NOT NULL,
                ${EventTable.CREATED_AT} INTEGER NOT NULL,
                ${EventTable.UPDATED_AT} INTEGER NOT NULL,
                FOREIGN KEY (${EventTable.ORGANIZER_ID}) REFERENCES ${UserTable.NAME}(${UserTable.ID}) ON DELETE CASCADE
            )
        """

        private const val CREATE_BOOKINGS = """
            CREATE TABLE ${BookingTable.NAME} (
                ${BookingTable.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${BookingTable.EVENT_ID} INTEGER NOT NULL,
                ${BookingTable.USER_ID} INTEGER NOT NULL,
                ${BookingTable.STATUS} TEXT NOT NULL CHECK(${BookingTable.STATUS} IN ('CONFIRMED','CANCELLED')),
                ${BookingTable.BOOKED_AT} INTEGER NOT NULL,
                FOREIGN KEY (${BookingTable.EVENT_ID}) REFERENCES ${EventTable.NAME}(${EventTable.ID}) ON DELETE CASCADE,
                FOREIGN KEY (${BookingTable.USER_ID}) REFERENCES ${UserTable.NAME}(${UserTable.ID}) ON DELETE CASCADE,
                UNIQUE(${BookingTable.EVENT_ID}, ${BookingTable.USER_ID})
            )
        """

        private val CREATE_INDEXES = listOf(
            "CREATE INDEX idx_events_date ON ${EventTable.NAME}(${EventTable.EVENT_DATE})",
            "CREATE INDEX idx_events_category ON ${EventTable.NAME}(${EventTable.CATEGORY})",
            "CREATE INDEX idx_events_status ON ${EventTable.NAME}(${EventTable.STATUS})",
            "CREATE INDEX idx_events_organizer ON ${EventTable.NAME}(${EventTable.ORGANIZER_ID})",
            "CREATE INDEX idx_bookings_event_status ON ${BookingTable.NAME}(${BookingTable.EVENT_ID}, ${BookingTable.STATUS})",
            "CREATE INDEX idx_bookings_user ON ${BookingTable.NAME}(${BookingTable.USER_ID})"
        )
    }
}
