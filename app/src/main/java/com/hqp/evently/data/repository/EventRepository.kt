package com.hqp.evently.data.repository

import android.content.ContentValues
import com.hqp.evently.data.db.DatabaseContract.BookingTable
import com.hqp.evently.data.db.DatabaseContract.EventTable
import com.hqp.evently.data.db.DatabaseContract.UserTable
import com.hqp.evently.data.db.EventlyDbHelper
import com.hqp.evently.data.model.Event
import com.hqp.evently.data.model.EventFilter
import com.hqp.evently.data.model.EventInput
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.data.model.Role
import com.hqp.evently.data.model.User
import com.hqp.evently.util.DateFormats
import com.hqp.evently.util.Validators
import java.util.Calendar

class EventRepository(private val dbHelper: EventlyDbHelper) {

    fun getVisibleEvents(filter: EventFilter, viewer: User?): List<Event> {
        val (visibility, visibilityArgs) = visibilityCondition(viewer)
        val args = visibilityArgs.toMutableList()
        val conditions = mutableListOf(visibility)

        if (filter.query.isNotBlank()) {
            val like = "%${filter.query.trim()}%"
            conditions.add(
                "(e.${EventTable.TITLE} LIKE ? OR e.${EventTable.DESCRIPTION} LIKE ? OR " +
                    "e.${EventTable.CATEGORY} LIKE ? OR e.${EventTable.LOCATION} LIKE ? OR u.${UserTable.FULL_NAME} LIKE ?)"
            )
            repeat(5) { args.add(like) }
        }
        filter.category?.let {
            conditions.add("e.${EventTable.CATEGORY} = ?")
            args.add(it)
        }
        filter.status?.let {
            conditions.add("e.${EventTable.STATUS} = ?")
            args.add(it.name)
        }
        filter.dateFromMillis?.let {
            conditions.add("e.${EventTable.EVENT_DATE} >= ?")
            args.add(it.toString())
        }
        filter.dateToMillis?.let {
            conditions.add("e.${EventTable.EVENT_DATE} <= ?")
            args.add(it.toString())
        }

        val where = if (conditions.isEmpty()) "" else "WHERE ${conditions.joinToString(" AND ")}"
        val direction = if (filter.ascending) "ASC" else "DESC"
        val sql = """
            $SELECT_COLUMNS
            $where
            ORDER BY ${filter.sortBy.column} $direction, e.${EventTable.ID} ASC
        """.trimIndent()

        // First argument of SELECT_COLUMNS is the viewer id for the EXISTS subquery.
        val cursor = dbHelper.readableDatabase.rawQuery(sql, arrayOf(viewer?.id.toString() ?: "-1") + args.toTypedArray())
        return cursor.use { buildList { while (it.moveToNext()) add(it.toEvent()) } }
    }

    fun getById(eventId: Long, viewer: User?): Event? {
        val (visibility, visibilityArgs) = visibilityCondition(viewer)
        val sql = "$SELECT_COLUMNS WHERE $visibility AND e.${EventTable.ID} = ?"
        val args = arrayOf(viewer?.id.toString() ?: "-1") + visibilityArgs + eventId.toString()
        return dbHelper.readableDatabase.rawQuery(sql, args).use {
            if (it.moveToFirst()) it.toEvent() else null
        }
    }

    private fun visibilityCondition(viewer: User?): Pair<String, List<String>> = when (viewer?.role) {
        Role.CLIENT, null -> "e.${EventTable.STATUS} = 'PUBLISHED'" to emptyList()
        Role.ORGANIZER -> "(e.${EventTable.STATUS} = 'PUBLISHED' OR e.${EventTable.ORGANIZER_ID} = ?)" to
            listOf(viewer.id.toString())
        Role.ADMIN -> "1 = 1" to emptyList()
    }

    fun getCategories(): List<String> {
        val cursor = dbHelper.readableDatabase.rawQuery(
            "SELECT DISTINCT ${EventTable.CATEGORY} FROM ${EventTable.NAME} ORDER BY ${EventTable.CATEGORY} COLLATE NOCASE",
            null
        )
        return cursor.use { buildList { while (it.moveToNext()) add(it.getString(0)) } }
    }

    fun create(input: EventInput, actor: User): Result<Event> {
        if (actor.role !in setOf(Role.ADMIN, Role.ORGANIZER)) {
            return Result.failure(SecurityException("Action réservée aux organisateurs"))
        }
        val checked = validateInput(input)
        if (checked != null) return Result.failure(IllegalArgumentException(checked))

        val now = System.currentTimeMillis()
        val values = input.toContentValues().apply {
            put(EventTable.ORGANIZER_ID, actor.id)
            put(EventTable.CREATED_AT, now)
            put(EventTable.UPDATED_AT, now)
        }
        return runCatching {
            val id = dbHelper.writableDatabase.insertOrThrow(EventTable.NAME, null, values)
            getById(id, actor) ?: error("Impossible de charger l'événement créé")
        }
    }

    fun update(eventId: Long, input: EventInput, actor: User): Result<Event> {
        val existing = getById(eventId, actor)
            ?: return Result.failure(IllegalStateException("Événement introuvable"))
        if (actor.role != Role.ADMIN && existing.organizerId != actor.id) {
            return Result.failure(SecurityException("Vous ne pouvez modifier que vos propres événements"))
        }
        if (input.capacity < existing.confirmedBookings) {
            return Result.failure(IllegalStateException(
                "La capacité ne peut pas être inférieure à ${existing.confirmedBookings} réservations confirmées"
            ))
        }
        val sameDate = DateFormats.toInputText(existing.eventDateMillis) == DateFormats.toInputText(input.eventDateMillis)
        val checked = validateInput(input, allowPastDate = sameDate)
        if (checked != null) return Result.failure(IllegalArgumentException(checked))

        val values = input.toContentValues().apply { put(EventTable.UPDATED_AT, System.currentTimeMillis()) }
        return runCatching {
            val rows = dbHelper.writableDatabase.update(
                EventTable.NAME, values, "${EventTable.ID} = ?", arrayOf(eventId.toString())
            )
            if (rows == 0) throw IllegalStateException("Mise à jour impossible")
            getById(eventId, actor) ?: existing
        }
    }

    fun delete(eventId: Long, actor: User): Result<Unit> {
        val existing = getById(eventId, actor)
            ?: return Result.failure(IllegalStateException("Événement introuvable"))
        if (actor.role != Role.ADMIN && existing.organizerId != actor.id) {
            return Result.failure(SecurityException("Vous ne pouvez supprimer que vos propres événements"))
        }
        val db = dbHelper.writableDatabase
        return runCatching {
            db.beginTransaction()
            try {
                db.delete(BookingTable.NAME, "${BookingTable.EVENT_ID} = ?", arrayOf(eventId.toString()))
                db.delete(EventTable.NAME, "${EventTable.ID} = ?", arrayOf(eventId.toString()))
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }

    private fun validateInput(input: EventInput, allowPastDate: Boolean = false): String? {
        val validation = Validators.validateEvent(
            title = input.title,
            description = input.description,
            category = input.category,
            location = input.location,
            dateText = DateFormats.toInputText(input.eventDateMillis),
            capacityText = input.capacity.toString(),
            priceText = input.price.toString(),
            nowMillis = if (allowPastDate) 0L else System.currentTimeMillis()
        )
        return validation.errors.values.firstOrNull()
    }

    private fun EventInput.toContentValues(): ContentValues = ContentValues().apply {
        put(EventTable.TITLE, title.trim())
        put(EventTable.DESCRIPTION, description.trim())
        put(EventTable.CATEGORY, category.trim())
        put(EventTable.LOCATION, location.trim())
        put(EventTable.EVENT_DATE, eventDateMillis)
        put(EventTable.CAPACITY, capacity)
        put(EventTable.PRICE, price)
        put(EventTable.STATUS, status.name)
    }

    private fun android.database.Cursor.toEvent(): Event {
        val col = { name: String -> getColumnIndexOrThrow(name) }
        return Event(
            id = getLong(col(EventTable.ID)),
            title = getString(col(EventTable.TITLE)),
            description = getString(col(EventTable.DESCRIPTION)),
            category = getString(col(EventTable.CATEGORY)),
            location = getString(col(EventTable.LOCATION)),
            eventDateMillis = getLong(col(EventTable.EVENT_DATE)),
            capacity = getInt(col(EventTable.CAPACITY)),
            price = getDouble(col(EventTable.PRICE)),
            status = EventStatus.from(getString(col(EventTable.STATUS))),
            organizerId = getLong(col(EventTable.ORGANIZER_ID)),
            organizerName = getString(col("organizer_name")),
            confirmedBookings = getInt(col("confirmed_bookings")),
            isBookedByCurrentUser = getInt(col("booked_by_user")) == 1
        )
    }

    /** Nearest date boundary for the "Cette semaine" quick filter. */
    fun startOfNextSevenDays(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private companion object {
        val SELECT_COLUMNS = """
            SELECT e.${EventTable.ID} AS ${EventTable.ID}, e.${EventTable.TITLE} AS ${EventTable.TITLE},
                   e.${EventTable.DESCRIPTION} AS ${EventTable.DESCRIPTION}, e.${EventTable.CATEGORY} AS ${EventTable.CATEGORY},
                   e.${EventTable.LOCATION} AS ${EventTable.LOCATION}, e.${EventTable.EVENT_DATE} AS ${EventTable.EVENT_DATE},
                   e.${EventTable.CAPACITY} AS ${EventTable.CAPACITY}, e.${EventTable.PRICE} AS ${EventTable.PRICE},
                   e.${EventTable.STATUS} AS ${EventTable.STATUS}, e.${EventTable.ORGANIZER_ID} AS ${EventTable.ORGANIZER_ID},
                   u.${UserTable.FULL_NAME} AS organizer_name,
                   (SELECT COUNT(*) FROM ${BookingTable.NAME} b
                    WHERE b.${BookingTable.EVENT_ID} = e.${EventTable.ID}
                      AND b.${BookingTable.STATUS} = 'CONFIRMED') AS confirmed_bookings,
                   EXISTS(SELECT 1 FROM ${BookingTable.NAME} b
                          WHERE b.${BookingTable.EVENT_ID} = e.${EventTable.ID}
                            AND b.${BookingTable.USER_ID} = ?
                            AND b.${BookingTable.STATUS} = 'CONFIRMED') AS booked_by_user
            FROM ${EventTable.NAME} e
            JOIN ${UserTable.NAME} u ON u.${UserTable.ID} = e.${EventTable.ORGANIZER_ID}
        """.trimIndent()
    }
}
