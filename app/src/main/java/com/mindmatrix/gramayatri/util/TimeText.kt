package com.mindmatrix.gramayatri.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object TimeText {
    fun eta(millis: Long?): String {
        if (millis == null) return "Pending"
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
    }

    fun minutes(minutes: Int?): String {
        if (minutes == null) return "Passed"
        return when {
            minutes <= 0 -> "Arriving"
            minutes == 1 -> "1 min"
            else -> "$minutes min"
        }
    }

    fun ago(nowMillis: Long, pastMillis: Long): String {
        val minutes = abs(nowMillis - pastMillis) / 60_000L
        return when {
            minutes < 1 -> "just now"
            minutes == 1L -> "1 min ago"
            minutes < 60 -> "$minutes min ago"
            else -> "${minutes / 60} hr ago"
        }
    }
}
