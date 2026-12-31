package com.hqp.evently.data.repository

import android.content.ContentValues
import com.hqp.evently.data.db.DatabaseContract.BookingTable
import com.hqp.evently.data.db.DatabaseContract.EventTable
import com.hqp.evently.data.db.DatabaseContract.UserTable
import com.hqp.evently.data.db.EventlyDbHelper
import com.hqp.evently.data.model.Booking
import com.hqp.evently.data.model.BookingStatus
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.data.model.Role
import com.hqp.evently.data.model.User

class BookingRepository(private val dbHelper: EventlyDbHelper) {

    fun book(eventId: Long, user: User): Result<Booking> {
        val db = dbHelper.writableDatabase
        return runCatching {
            db.beginTransaction()
            try {
                val eventCursor = db.rawQuery(
                    "SELECT ${EventTable.STATUS}, ${EventTable.EVENT_DATE}, ${EventTable.CAPACITY}, ${EventTable.TITLE} " +
                        "FROM ${EventTable.NAME} WHERE ${EventTable.ID} = ?",
                    arrayOf(eventId.toString())
                )
                val event = eventCursor.use {
                    if (it.moveToFirst()) {
                        BookingEventInfo(
                            status = EventStatus.from(it.getString(it.getColumnIndexOrThrow(EventTable.STATUS))),
                            dateMillis = it.getLong(it.getColumnIndexOrThrow(EventTable.EVENT_DATE)),
                            capacity = it.getInt(it.getColumnIndexOrThrow(EventTable.CAPACITY))
                        )
                    } else throw IllegalStateException("Événement introuvable")
                }
                if (event.status != EventStatus.PUBLISHED) throw IllegalStateException("Cet événement n'est pas ouvert aux réservations")
                if (event.dateMillis <= System.currentTimeMillis()) throw IllegalStateException("Cet événement est déjà passé")

                val existing = db.rawQuery(
                    "SELECT ${BookingTable.ID}, ${BookingTable.STATUS} FROM ${BookingTable.NAME} " +
                        "WHERE ${BookingTable.EVENT_ID} = ? AND ${BookingTable.USER_ID} = ?",
                    arrayOf(eventId.toString(), user.id.toString())
                ).use {
                    if (it.moveToFirst()) {
                        it.getLong(it.getColumnIndexOrThrow(BookingTable.ID)) to
                            BookingStatus.from(it.getString(it.getColumnIndexOrThrow(BookingTable.STATUS)))
                    } else null
                }
                if (existing?.second == BookingStatus.CONFIRMED) {
                    throw IllegalStateException("Vous êtes déjà inscrit à cet événement")
                }

                val confirmed = db.rawQuery(
                    "SELECT COUNT(*) FROM ${BookingTable.NAME} WHERE ${BookingTable.EVENT_ID} = ? " +
                        "AND ${BookingTable.STATUS} = 'CONFIRMED'",
                    arrayOf(eventId.toString())
                ).use { if (it.moveToFirst()) it.getInt(0) else 0 }
                if (confirmed >= event.capacity) throw IllegalStateException("Cet événement est complet")

                val now = System.currentTimeMillis()
                if (existing != null) {
                    val values = ContentValues().apply {
                        put(BookingTable.STATUS, BookingStatus.CONFIRMED.name)
                        put(BookingTable.BOOKED_AT, now)
                    }
                    db.update(BookingTable.NAME, values, "${BookingTable.ID} = ?", arrayOf(existing.first.toString()))
                } else {
                    val values = ContentValues().apply {
                        put(BookingTable.EVENT_ID, eventId)
                        put(BookingTable.USER_ID, user.id)
                        put(BookingTable.STATUS, BookingStatus.CONFIRMED.name)
                        put(BookingTable.BOOKED_AT, now)
                    }
                    db.insertOrThrow(BookingTable.NAME, null, values)
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
            getBookingForEventAndUser(eventId, user.id)
                ?: throw IllegalStateException("Impossible de charger la réservation")
        }
    }

    fun cancel(bookingId: Long, actor: User): Result<Unit> {
        val booking = dbHelper.readableDatabase.rawQuery(
            "SELECT ${BookingTable.ID}, ${BookingTable.USER_ID}, ${BookingTable.STATUS} " +
                "FROM ${BookingTable.NAME} WHERE ${BookingTable.ID} = ?",
            arrayOf(bookingId.toString())
        ).use {
            if (it.moveToFirst()) {
                Triple(
                    it.getLong(it.getColumnIndexOrThrow(BookingTable.ID)),
                    it.getLong(it.getColumnIndexOrThrow(BookingTable.USER_ID)),
                    BookingStatus.from(it.getString(it.getColumnIndexOrThrow(BookingTable.STATUS)))
                )
            } else null
        } ?: return Result.failure(IllegalStateException("Réservation introuvable"))

        if (actor.role != Role.ADMIN && booking.second != actor.id) {
            return Result.failure(SecurityException("Action non autorisée"))
        }
        if (booking.third == BookingStatus.CANCELLED) {
            return Result.failure(IllegalStateException("Cette réservation est déjà annulée"))
        }
        val values = ContentValues().apply { put(BookingTable.STATUS, BookingStatus.CANCELLED.name) }
        val rows = dbHelper.writableDatabase.update(
            BookingTable.NAME, values, "${BookingTable.ID} = ?", arrayOf(bookingId.toString())
        )
        return if (rows > 0) Result.success(Unit) else Result.failure(IllegalStateException("Annulation impossible"))
    }

    /** Upcoming events come first, soonest at the top; past ones follow. */
    fun getBookingsForUser(userId: Long, status: BookingStatus? = null): List<Booking> {
        val selection = mutableListOf("b.${BookingTable.USER_ID} = ?")
        val args = mutableListOf(userId.toString())
        status?.let {
            selection.add("b.${BookingTable.STATUS} = ?")
            args.add(it.name)
        }
        val sql = """
            $SELECT_COLUMNS
            WHERE ${selection.joinToString(" AND ")}
            ORDER BY e.${EventTable.EVENT_DATE} <= ${System.currentTimeMillis()}, e.${EventTable.EVENT_DATE} ASC
        """.trimIndent()
        return dbHelper.readableDatabase.rawQuery(sql, args.toTypedArray()).use {
            buildList { while (it.moveToNext()) add(it.toBooking()) }
        }
    }

    fun getBookingsForEvent(eventId: Long, actor: User): Result<List<Booking>> {
        val eventCursor = dbHelper.readableDatabase.rawQuery(
            "SELECT ${EventTable.ORGANIZER_ID} FROM ${EventTable.NAME} WHERE ${EventTable.ID} = ?",
            arrayOf(eventId.toString())
        )
        val organizerId = eventCursor.use {
            if (it.moveToFirst()) it.getLong(it.getColumnIndexOrThrow(EventTable.ORGANIZER_ID)) else null
        } ?: return Result.failure(IllegalStateException("Événement introuvable"))
        if (actor.role != Role.ADMIN && organizerId != actor.id) {
            return Result.failure(SecurityException("Action réservée à l'organisateur"))
        }
        val sql = "$SELECT_COLUMNS WHERE b.${BookingTable.EVENT_ID} = ? ORDER BY b.${BookingTable.BOOKED_AT} DESC"
        return Result.success(
            dbHelper.readableDatabase.rawQuery(sql, arrayOf(eventId.toString())).use {
                buildList { while (it.moveToNext()) add(it.toBooking()) }
            }
        )
    }

    fun getBookingForEventAndUser(eventId: Long, userId: Long): Booking? {
        val sql = "$SELECT_COLUMNS WHERE b.${BookingTable.EVENT_ID} = ? AND b.${BookingTable.USER_ID} = ?"
        return dbHelper.readableDatabase.rawQuery(sql, arrayOf(eventId.toString(), userId.toString())).use {
            if (it.moveToFirst()) it.toBooking() else null
        }
    }

    /** Loads a booking for its owner only, so a ticket cannot be opened from another account. */
    fun getOwnBooking(bookingId: Long, userId: Long): Booking? {
        val sql = "$SELECT_COLUMNS WHERE b.${BookingTable.ID} = ? AND b.${BookingTable.USER_ID} = ?"
        return dbHelper.readableDatabase.rawQuery(sql, arrayOf(bookingId.toString(), userId.toString())).use {
            if (it.moveToFirst()) it.toBooking() else null
        }
    }

    private data class BookingEventInfo(val status: EventStatus, val dateMillis: Long, val capacity: Int)

    private fun android.database.Cursor.toBooking(): Booking {
        val col = { name: String -> getColumnIndexOrThrow(name) }
        return Booking(
            id = getLong(col(BookingTable.ID)),
            eventId = getLong(col(BookingTable.EVENT_ID)),
            userId = getLong(col(BookingTable.USER_ID)),
            status = BookingStatus.from(getString(col("booking_status"))),
            bookedAtMillis = getLong(col(BookingTable.BOOKED_AT)),
            eventTitle = getString(col(EventTable.TITLE)),
            eventCategory = getString(col(EventTable.CATEGORY)),
            eventLocation = getString(col(EventTable.LOCATION)),
            eventDateMillis = getLong(col(EventTable.EVENT_DATE)),
            eventStatus = EventStatus.from(getString(col(EventTable.STATUS))),
            eventPrice = getDouble(col(EventTable.PRICE)),
            userName = getString(col("user_name"))
        )
    }

    private companion object {
        val SELECT_COLUMNS = """
            SELECT b.${BookingTable.ID}, b.${BookingTable.EVENT_ID}, b.${BookingTable.USER_ID},
                   b.${BookingTable.STATUS} AS booking_status, b.${BookingTable.BOOKED_AT},
                   e.${EventTable.TITLE}, e.${EventTable.CATEGORY}, e.${EventTable.LOCATION},
                   e.${EventTable.EVENT_DATE}, e.${EventTable.STATUS}, e.${EventTable.PRICE},
                   ${UserTable.FULL_NAME} AS user_name
            FROM ${BookingTable.NAME} b
            JOIN ${EventTable.NAME} e ON e.${EventTable.ID} = b.${BookingTable.EVENT_ID}
            JOIN ${UserTable.NAME} u ON u.${UserTable.ID} = b.${BookingTable.USER_ID}
        """.trimIndent()
    }
}
