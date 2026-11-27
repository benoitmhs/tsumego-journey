package com.mrsanglier.tsumegohero.core.extension

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Instant

fun Instant.daysUntil(
    other: Instant,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): Int {
    return this.daysUntil(other, timeZone)
}

/** Local days between the two dates: 23:00 to 01:00 the next day is 1 day, unlike [daysUntil]. */
fun Instant.calendarDaysUntil(
    other: Instant,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): Int = toLocalDateTime(timeZone).date.daysUntil(other.toLocalDateTime(timeZone).date)

/** @return the current local day as an [Instant] interval, start inclusive and end exclusive */
fun todayInterval(
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): OpenEndRange<Instant> = dayInterval(daysAgo = 0, timeZone = timeZone)

/** @return the local day [daysAgo] days back as an [Instant] interval, start inclusive and end exclusive */
fun dayInterval(
    daysAgo: Int,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): OpenEndRange<Instant> {
    val day = Clock.System.todayIn(timeZone).minus(daysAgo, DateTimeUnit.DAY)
    val startOfDay = day.atStartOfDayIn(timeZone)
    val endOfDay = day.plus(1, DateTimeUnit.DAY).atStartOfDayIn(timeZone)
    return startOfDay..<endOfDay
}
