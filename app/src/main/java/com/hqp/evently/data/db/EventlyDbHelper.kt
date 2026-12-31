package com.hqp.evently.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.hqp.evently.data.db.DatabaseContract.BookingTable
import com.hqp.evently.data.db.DatabaseContract.EventTable
import com.hqp.evently.data.db.DatabaseContract.UserTable
import java.util.Calendar
import java.util.Locale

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
        db.beginTransaction()
        try {
            DemoData.USERS.forEach { insertUser(db, it) }
            DemoData.EVENTS.forEach { insertEvent(db, it) }
            DemoData.BOOKINGS.forEachIndexed { index, booking -> insertBooking(db, index + 1L, booking) }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun insertUser(db: SQLiteDatabase, user: DemoData.DemoUser) {
        val values = ContentValues().apply {
            put(UserTable.ID, user.id)
            put(UserTable.FULL_NAME, user.name)
            put(UserTable.EMAIL, user.email)
            // 06 39 98 is reserved for fiction in France, so no number belongs to anyone.
            put(UserTable.PHONE, String.format(Locale.ROOT, "+33 6 39 98 00 %02d", user.id))
            put(UserTable.PASSWORD_HASH, user.hash)
            put(UserTable.PASSWORD_SALT, user.salt)
            put(UserTable.ROLE, user.role)
            put(UserTable.CREATED_AT, daysAgo(user.joinedDaysAgo))
        }
        db.insertOrThrow(UserTable.NAME, null, values)
    }

    private fun insertEvent(db: SQLiteDatabase, event: DemoData.DemoEvent) {
        val createdAt = daysAgo(DemoData.EVENTS_CREATED_DAYS_AGO)
        val values = ContentValues().apply {
            put(EventTable.ID, event.id)
            put(EventTable.TITLE, event.title)
            put(EventTable.DESCRIPTION, event.description)
            put(EventTable.CATEGORY, event.category)
            put(EventTable.LOCATION, event.location)
            put(EventTable.EVENT_DATE, dayAt(event.day, event.hour, event.minute))
            put(EventTable.CAPACITY, event.capacity)
            put(EventTable.PRICE, event.price)
            put(EventTable.STATUS, event.status)
            put(EventTable.ORGANIZER_ID, event.organizerId)
            put(EventTable.CREATED_AT, createdAt)
            put(EventTable.UPDATED_AT, createdAt)
        }
        db.insertOrThrow(EventTable.NAME, null, values)
    }

    private fun insertBooking(db: SQLiteDatabase, id: Long, booking: DemoData.DemoBooking) {
        val values = ContentValues().apply {
            put(BookingTable.ID, id)
            put(BookingTable.EVENT_ID, booking.eventId)
            put(BookingTable.USER_ID, booking.userId)
            put(BookingTable.STATUS, booking.status)
            put(BookingTable.BOOKED_AT, daysAgo(booking.daysAgo))
        }
        db.insertOrThrow(BookingTable.NAME, null, values)
    }

    private fun daysAgo(days: Int): Long =
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -days) }.timeInMillis

    private fun dayAt(daysFromNow: Int, hour: Int, minute: Int): Long =
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, daysFromNow)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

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
