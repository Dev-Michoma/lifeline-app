package com.lifeline.app

import android.content.Context
import android.provider.CallLog
import kotlin.random.Random

const val DAY = 24L * 60 * 60 * 1000
const val WEEK = 7 * DAY

data class CallEntry(
    val key: String,
    val number: String,
    val name: String,
    val type: Int,
    val date: Long,
    val duration: Long
)

/** One person, with all their calls sorted newest first. */
data class Person(
    val key: String,
    val name: String,
    val number: String,
    val calls: List<CallEntry>
) {
    val total: Int get() = calls.size
    val lastDate: Long get() = calls.first().date
    val firstDate: Long get() = calls.last().date
}

fun buildPeople(calls: List<CallEntry>, hidden: Set<String>): List<Person> =
    calls.groupBy { it.key }
        .filterKeys { it !in hidden }
        .map { (key, list) ->
            val sorted = list.sortedByDescending { it.date }
            val named = sorted.firstOrNull { it.name != it.number }
            Person(key, named?.name ?: sorted.first().number, sorted.first().number, sorted)
        }
        .sortedByDescending { it.total }

object CallLoader {

    /** Reads the device call log. Needs the READ_CALL_LOG permission. */
    fun load(ctx: Context): List<CallEntry> {
        val out = mutableListOf<CallEntry>()
        val projection = arrayOf(
            CallLog.Calls.NUMBER,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.TYPE,
            CallLog.Calls.DATE,
            CallLog.Calls.DURATION
        )
        try {
            ctx.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                projection,
                null,
                null,
                CallLog.Calls.DATE + " DESC"
            )?.use { c ->
                while (c.moveToNext()) {
                    val number = c.getString(0) ?: ""
                    if (number.isBlank()) continue
                    val digits = number.filter { it.isDigit() }.takeLast(9)
                    val key = if (digits.isEmpty()) number else digits
                    val cached = c.getString(1)
                    val name = if (cached.isNullOrBlank()) number else cached
                    out.add(CallEntry(key, number, name, c.getInt(2), c.getLong(3), c.getLong(4)))
                }
            }
        } catch (e: SecurityException) {
            // permission missing: return what we have
        }
        return out
    }

    private data class Spec(
        val name: String,
        val number: String,
        val startDaysAgo: Int,
        val endDaysAgo: Int,
        val perDay: Double
    )

    /** Made-up call history so the app can be explored without real data. */
    fun sample(): List<CallEntry> {
        val now = System.currentTimeMillis()
        val rnd = Random(42)
        val specs = listOf(
            Spec("Mum", "+10000000001", 365, 0, 1.4),
            Spec("Amara", "+10000000002", 365, 0, 0.95),
            Spec("Jordan", "+10000000003", 365, 0, 0.45),
            Spec("Sam", "+10000000004", 365, 0, 0.3),
            Spec("Leila", "+10000000005", 21, 0, 0.35),
            Spec("Dr. Patel", "+10000000006", 70, 42, 0.12),
            Spec("Rohan", "+10000000007", 150, 45, 0.3)
        )
        val types = listOf(1, 2, 2, 3)
        val out = mutableListOf<CallEntry>()
        for (s in specs) {
            val digits = s.number.filter { it.isDigit() }.takeLast(9)
            for (d in s.startDaysAgo downTo s.endDaysAgo) {
                var n = s.perDay.toInt()
                if (rnd.nextDouble() < s.perDay - n) n++
                repeat(n) {
                    val type = types[rnd.nextInt(types.size)]
                    val dur = if (type == 3) 0L else (30 + rnd.nextInt(1500)).toLong()
                    val ts = now - d * DAY - rnd.nextLong(0, DAY)
                    if (ts < now) out.add(CallEntry(digits, s.number, s.name, type, ts, dur))
                }
            }
        }
        return out
    }
}
