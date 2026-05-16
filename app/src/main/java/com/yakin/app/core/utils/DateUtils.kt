package com.yakin.app.core.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault())

    fun formatTime(timestampMs: Long): String = timeFormat.format(Date(timestampMs))
    fun formatDate(timestampMs: Long): String = dateFormat.format(Date(timestampMs))
    fun formatDateTime(timestampMs: Long): String = dateTimeFormat.format(Date(timestampMs))

    /** Parses "HH:mm" schedule times to today's epoch millis. */
    fun parseScheduleTimeToTodayMs(timeString: String): Long? = try {
        val parts = timeString.split(":")
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, parts[0].toInt())
            set(Calendar.MINUTE, parts[1].toInt())
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        calendar.timeInMillis
    } catch (e: Exception) {
        null
    }

    fun millisUntil(targetMs: Long): Long = (targetMs - System.currentTimeMillis()).coerceAtLeast(0L)

    fun isToday(timestampMs: Long): Boolean {
        val today = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = timestampMs }
        return today.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
                today.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
    }

    fun startOfDayMs(timestampMs: Long): Long = Calendar.getInstance().apply {
        timeInMillis = timestampMs
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun endOfDayMs(timestampMs: Long): Long = Calendar.getInstance().apply {
        timeInMillis = timestampMs
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }.timeInMillis

    fun hoursAgo(hours: Long): Long = System.currentTimeMillis() - (hours * 60 * 60 * 1000L)

    fun relativeTimeLabel(timestampMs: Long): String {
        val diffMs = System.currentTimeMillis() - timestampMs
        val minutes = diffMs / 60_000
        val hours = minutes / 60
        val days = hours / 24
        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "$minutes min ago"
            hours < 24 -> "$hours hr ago"
            days == 1L -> "Yesterday"
            else -> formatDate(timestampMs)
        }
    }
}
