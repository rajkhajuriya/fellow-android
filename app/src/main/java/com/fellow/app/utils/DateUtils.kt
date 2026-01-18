package com.fellow.app.utils

import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object DateUtils {

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    private val shortDateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

    /**
     * Format date with relative labels like "Today", "Tomorrow", "Yesterday"
     */
    fun formatDateRelative(date: Date): String {
        val calendar = Calendar.getInstance()
        val today = calendar.time

        // Reset time to midnight for accurate day comparison
        calendar.time = today
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val todayMidnight = calendar.time

        calendar.time = date
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val dateMidnight = calendar.time

        val daysDiff = TimeUnit.MILLISECONDS.toDays(dateMidnight.time - todayMidnight.time)

        return when (daysDiff.toInt()) {
            0 -> "Today"
            1 -> "Tomorrow"
            -1 -> "Yesterday"
            in 2..6 -> {
                val dayOfWeek = SimpleDateFormat("EEEE", Locale.getDefault()).format(date)
                dayOfWeek // Monday, Tuesday, etc.
            }
            else -> shortDateFormat.format(date) // MMM dd
        }
    }

    /**
     * Format date range for trip display
     */
    fun formatDateRange(startDate: Date, endDate: Date): String {
        val start = formatDateRelative(startDate)
        val end = formatDateRelative(endDate)

        // If same day
        if (isSameDay(startDate, endDate)) {
            return start
        }

        return "$start - $end"
    }

    /**
     * Format full date (MMM dd, yyyy)
     */
    fun formatDate(date: Date): String {
        return dateFormat.format(date)
    }

    /**
     * Format date range with full dates
     */
    fun formatFullDateRange(startDate: Date, endDate: Date): String {
        return "${formatDate(startDate)} - ${formatDate(endDate)}"
    }

    /**
     * Get trip duration in days
     */
    fun getTripDuration(startDate: Date, endDate: Date): Int {
        val diff = endDate.time - startDate.time
        return TimeUnit.MILLISECONDS.toDays(diff).toInt() + 1
    }

    /**
     * Format duration string
     */
    fun formatDuration(days: Int): String {
        return when {
            days == 1 -> "1 day"
            days < 7 -> "$days days"
            days < 14 -> "1 week"
            days < 30 -> "${days / 7} weeks"
            else -> "${days / 30} months"
        }
    }

    private fun isSameDay(date1: Date, date2: Date): Boolean {
        val cal1 = Calendar.getInstance().apply { time = date1 }
        val cal2 = Calendar.getInstance().apply { time = date2 }

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}
