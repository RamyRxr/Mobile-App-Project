package com.hqp.evently.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormats {
    private const val DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm"
    private const val DISPLAY_PATTERN = "EEE d MMM yyyy, HH:mm"
    private const val LONG_DATE_PATTERN = "EEEE d MMMM yyyy"
    private const val SHORT_DATE_PATTERN = "d MMM yyyy"
    private const val DAY_PATTERN = "dd"
    private const val MONTH_PATTERN = "MMM"
    private const val TIME_PATTERN = "HH:mm"

    private fun format(pattern: String, millis: Long): String =
        SimpleDateFormat(pattern, Locale.FRENCH).format(Date(millis))

    fun toInputText(millis: Long): String = format(DATE_TIME_PATTERN, millis)
    fun toDisplayText(millis: Long): String = format(DISPLAY_PATTERN, millis).capitalizeFirst()
    fun toLongDate(millis: Long): String = format(LONG_DATE_PATTERN, millis).capitalizeFirst()
    fun toShortDate(millis: Long): String = format(SHORT_DATE_PATTERN, millis)
    fun toDay(millis: Long): String = format(DAY_PATTERN, millis)
    fun toMonth(millis: Long): String = format(MONTH_PATTERN, millis).trimEnd('.').uppercase(Locale.FRENCH)
    fun toTime(millis: Long): String = format(TIME_PATTERN, millis)

    private fun String.capitalizeFirst(): String = replaceFirstChar { it.titlecase(Locale.FRENCH) }
}
