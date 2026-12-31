package com.hqp.evently.data.model

import java.time.Instant
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

/** Period filter for the event list. Both bounds are inclusive; null means open-ended. */
enum class DateRange(val label: String) {
    UPCOMING("À venir"),
    NEXT_SEVEN_DAYS("7 prochains jours"),
    THIS_MONTH("Ce mois-ci"),
    PAST("Passés"),
    ALL("Toutes les dates");

    data class Bounds(val fromMillis: Long?, val toMillis: Long?)

    fun bounds(nowMillis: Long, zone: ZoneId = ZoneId.systemDefault()): Bounds {
        val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        return when (this) {
            UPCOMING -> Bounds(nowMillis, null)
            NEXT_SEVEN_DAYS -> Bounds(nowMillis, endOfDay(today.plusDays(DAYS_IN_WEEK), zone))
            THIS_MONTH -> Bounds(nowMillis, endOfDay(today.with(TemporalAdjusters.lastDayOfMonth()), zone))
            PAST -> Bounds(null, nowMillis - 1)
            ALL -> Bounds(null, null)
        }
    }

    private fun endOfDay(date: java.time.LocalDate, zone: ZoneId): Long =
        date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1

    private companion object {
        const val DAYS_IN_WEEK = 7L
    }
}
