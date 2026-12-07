package com.usmanini.briojot.ui.components

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Formats timestamps cleanly for note cards and the editor metadata bar.
 */
object DateTimeFormatters {
    fun formatEditedTimestamp(epochMillis: Long): String {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = epochMillis }
        val sameDay = now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)

        return if (sameDay) {
            val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
            "Today, ${timeFormat.format(Date(epochMillis))}"
        } else {
            val dateTimeFormat = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
            dateTimeFormat.format(Date(epochMillis))
        }
    }

    fun formatShortDate(epochMillis: Long): String {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = epochMillis }
        val sameDay = now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)

        val pattern = if (sameDay) "h:mm a" else "MMM d"
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(epochMillis))
    }
}
