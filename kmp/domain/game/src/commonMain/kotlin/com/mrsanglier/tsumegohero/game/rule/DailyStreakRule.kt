package com.mrsanglier.tsumegohero.game.rule

import com.mrsanglier.tsumegohero.core.extension.calendarDaysUntil
import kotlinx.datetime.TimeZone
import kotlin.time.Instant

/** The daily streak grows with the first problem solved of each day, whatever the mode. */
object DailyStreakRule {

    /**
     * @param lastSuccessDate previous solved problem, before the current one
     * @return the streak once a problem is solved at [now]
     */
    fun afterSuccess(
        streak: Int,
        lastSuccessDate: Instant?,
        now: Instant,
        timeZone: TimeZone = TimeZone.currentSystemDefault(),
    ): Int = when (lastSuccessDate?.calendarDaysUntil(now, timeZone)) {
        0 -> maxOf(streak, 1)
        1 -> streak + 1
        else -> 1
    }
}
