package com.lifeline.app

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun initials(name: String): String {
    val parts = name.trim().split(" ").filter { it.isNotEmpty() }
    if (parts.isEmpty()) return "?"
    val first = parts[0]
    if (first[0].isDigit() || first[0] == '+') return "#"
    val s = if (parts.size >= 2) "${parts[0].first()}${parts[1].first()}" else first.take(2)
    return s.replaceFirstChar { it.uppercase() }
}

fun typeLabel(type: Int): String = when (type) {
    1 -> "Incoming"
    2 -> "Outgoing"
    3 -> "Missed"
    5 -> "Declined"
    6 -> "Blocked"
    else -> "Call"
}

fun fmtDuration(sec: Long): String = when {
    sec <= 0L -> "0s"
    sec < 60L -> "${sec}s"
    sec < 3600L -> "${sec / 60} min"
    else -> "${sec / 3600}h ${(sec % 3600) / 60}m"
}

fun ago(ts: Long, now: Long = System.currentTimeMillis()): String {
    val days = ((now - ts) / DAY).toInt()
    return when {
        days <= 0 -> "Today"
        days == 1 -> "Yesterday"
        days < 14 -> "$days days ago"
        days < 60 -> "${days / 7} weeks ago"
        else -> "${days / 30} months ago"
    }
}

fun fmtDate(ts: Long): String =
    SimpleDateFormat("EEE d MMM, HH:mm", Locale.getDefault()).format(Date(ts))

fun fmtMonth(ts: Long): String =
    SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(Date(ts))

/** Monday = 0 ... Sunday = 6 */
fun weekdayIndex(ts: Long): Int {
    val dow = Calendar.getInstance().apply { timeInMillis = ts }.get(Calendar.DAY_OF_WEEK)
    return (dow + 5) % 7
}
