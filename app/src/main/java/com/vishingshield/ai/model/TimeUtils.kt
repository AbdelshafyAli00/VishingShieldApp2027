
package com.vishingshield.ai.model

import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/*
 * Shared time utilities used by calls, messages,
 * and any future time-based features.
 *
 * This ensures consistent date grouping across the app.
 */

internal const val MINUTE_MS = 60_000L
internal const val HOUR_MS = 60 * MINUTE_MS
internal const val DAY_MS = 24 * HOUR_MS

// Day groups displayed as section headers.
// Their order matches the display order in the screen.
enum class DayGroup {
    Today,
    Yesterday,
    ThisWeek,
    Earlier
}

/*
 * Determines the group based on calendar dates,
 * not elapsed hours.
 *
 * For example, a message from 11 PM yesterday
 * remains in Yesterday even if only two hours have passed.
 */
fun dayGroupOf(
    timestamp: Long,
    now: Long = System.currentTimeMillis()
): DayGroup {
    val zone = ZoneId.systemDefault()

    val day = Instant.ofEpochMilli(timestamp)
        .atZone(zone)
        .toLocalDate()

    val today = Instant.ofEpochMilli(now)
        .atZone(zone)
        .toLocalDate()

    return when (ChronoUnit.DAYS.between(day, today)) {
        in Long.MIN_VALUE..0L -> DayGroup.Today
        1L -> DayGroup.Yesterday
        in 2L..6L -> DayGroup.ThisWeek
        else -> DayGroup.Earlier
    }
}

// Returns a timestamp from a specified duration ago.
fun millisAgo(
    minutes: Long = 0,
    hours: Long = 0,
    days: Long = 0
): Long =
    System.currentTimeMillis() -
            minutes * MINUTE_MS -
            hours * HOUR_MS -
            days * DAY_MS
