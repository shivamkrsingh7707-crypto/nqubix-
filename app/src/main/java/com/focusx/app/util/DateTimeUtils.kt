package com.focusx.app.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object DateTimeUtils {
    private val dateKeyFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val displayDateFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault())
    private val fullDateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())
    private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())

    fun todayKey(): String = LocalDate.now().format(dateKeyFormatter)

    fun dateKeyFor(date: LocalDate): String = date.format(dateKeyFormatter)

    fun todayDisplayDate(): String = LocalDate.now().format(displayDateFormatter)

    fun formatDateKeyReadable(dateKey: String): String {
        val today = LocalDate.now()
        val parsed = runCatching { LocalDate.parse(dateKey, dateKeyFormatter) }.getOrNull() ?: return dateKey
        return when (parsed) {
            today -> "Today"
            today.minusDays(1) -> "Yesterday"
            else -> parsed.format(fullDateFormatter)
        }
    }

    fun formatEpochTime(epochMs: Long): String {
        val localTime = Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).toLocalTime()
        return localTime.format(timeFormatter)
    }

    fun formatCountdown(totalSeconds: Int): String {
        val clamped = totalSeconds.coerceAtLeast(0)
        val mins = clamped / 60
        val secs = clamped % 60
        return String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    fun formatDurationMinutes(totalMinutes: Int): String {
        val mins = totalMinutes.coerceAtLeast(0)
        val hours = mins / 60
        val remMins = mins % 60
        return when {
            hours > 0 && remMins > 0 -> "${hours}h ${remMins}m"
            hours > 0 -> "${hours}h"
            else -> "${remMins}m"
        }
    }

    fun formatDurationSeconds(totalSeconds: Int): String {
        val secs = totalSeconds.coerceAtLeast(0)
        val mins = secs / 60
        return if (mins == 0 && secs > 0) "${secs}s" else formatDurationMinutes(mins)
    }

    fun formatReminderTime(hour: Int, minute: Int): String {
        val period = if (hour < 12) "AM" else "PM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format(Locale.US, "%d:%02d %s", displayHour, minute, period)
    }

    fun shortDayLabel(date: LocalDate): String {
        return date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3)
    }

    fun calculateStreak(distinctDateKeysDesc: List<String>): Int {
        if (distinctDateKeysDesc.isEmpty()) return 0
        val dates = distinctDateKeysDesc.mapNotNull {
            runCatching { LocalDate.parse(it, dateKeyFormatter) }.getOrNull()
        }.distinct().sortedDescending()

        if (dates.isEmpty()) return 0
        val today = LocalDate.now()
        val first = dates.first()
        if (first != today && first != today.minusDays(1)) {
            return 0
        }

        var streak = 1
        var expected = first.minusDays(1)
        for (i in 1 until dates.size) {
            if (dates[i] == expected) {
                streak++
                expected = expected.minusDays(1)
            } else if (dates[i].isBefore(expected)) {
                break
            }
        }
        return streak
    }

    fun calculateBestStreak(distinctDateKeysDesc: List<String>): Int {
        if (distinctDateKeysDesc.isEmpty()) return 0
        val dates = distinctDateKeysDesc.mapNotNull {
            runCatching { LocalDate.parse(it, dateKeyFormatter) }.getOrNull()
        }.distinct().sorted()

        if (dates.isEmpty()) return 0
        var best = 1
        var current = 1
        for (i in 1 until dates.size) {
            if (dates[i] == dates[i - 1].plusDays(1)) {
                current++
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }
}
