package com.saksham.eventpulse.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    fun formatDate(timestamp: Long): String {
        if (timestamp <= 0L) return "TBA"
        val sdf = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatTime(timestamp: Long): String {
        if (timestamp <= 0L) return ""
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatDateShort(timestamp: Long): String {
        if (timestamp <= 0L) return "TBA"
        val sdf = SimpleDateFormat("MMM d", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatDayMonth(timestamp: Long): Pair<String, String> {
        if (timestamp <= 0L) return Pair("TBA", "")
        val dayFormat = SimpleDateFormat("dd", Locale.getDefault())
        val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
        val date = Date(timestamp)
        return Pair(dayFormat.format(date), monthFormat.format(date).uppercase())
    }

    fun formatDateTimeRange(startTime: Long, endTime: Long): String {
        if (startTime <= 0L) return "TBA"
        val startDateStr = formatDateShort(startTime)
        val startTimeStr = formatTime(startTime)

        if (endTime <= 0L) return "$startDateStr • $startTimeStr"

        val endDateStr = formatDateShort(endTime)
        val endTimeStr = formatTime(endTime)

        return if (startDateStr == endDateStr) {
            "$startDateStr • $startTimeStr - $endTimeStr"
        } else {
            "$startDateStr, $startTimeStr - $endDateStr, $endTimeStr"
        }
    }
}
