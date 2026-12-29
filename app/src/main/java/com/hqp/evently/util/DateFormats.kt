package com.hqp.evently.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormats {
    private const val DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm"
    private const val DISPLAY_PATTERN = "dd MMM yyyy • HH:mm"
    private const val DISPLAY_DATE_PATTERN = "dd MMM yyyy"

    private fun format(pattern: String, millis: Long): String =
        SimpleDateFormat(pattern, Locale.FRENCH).format(Date(millis))

    fun toInputText(millis: Long): String = format(DATE_TIME_PATTERN, millis)
    fun toDisplayText(millis: Long): String = format(DISPLAY_PATTERN, millis)
    fun toShortDate(millis: Long): String = format(DISPLAY_DATE_PATTERN, millis)
}
