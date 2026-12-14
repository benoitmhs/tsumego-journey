package com.mrsanglier.tsumegohero.domain.training.srs

import com.mrsanglier.tsumegohero.data.model.training.SrsCard
import com.mrsanglier.tsumegohero.data.model.training.SrsStatus
import com.mrsanglier.tsumegohero.domain.common.Config
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * SM-2 (Anki's historical algorithm) adapted to 5 grades:
 * - +++: (interval + days late / 2) × ease, ease + 0.05 (keeps the ease from only going down)
 * - +: interval × 1.2, ease − 0.15
 * - neutral: back tomorrow, nothing else changes
 * - -: interval × 0.5, ease − 0.20
 * - ---: 1 day, ease − 0.30
 *
 * @param fuzz spreads an interval of at least [Config.Srs.FUZZ_MIN_INTERVAL_DAYS] days, so the cards studied
 * together do not keep coming back the same day
 */
class Sm2SrsSchedulerDelegateImpl(
    private val fuzz: (intervalDays: Int) -> Int = ::randomFuzz,
) : SrsSchedulerDelegate {

    override fun firstCard(userTsumegoId: String, firstGrade: SrsGrade, today: LocalDate): SrsCard {
        val (intervalDays, ease) = when (firstGrade) {
            SrsGrade.Success -> Config.Srs.FIRST_SUCCESS_INTERVAL_DAYS to Config.Srs.FIRST_SUCCESS_EASE
            SrsGrade.HardSuccess -> Config.Srs.FIRST_HARD_SUCCESS_INTERVAL_DAYS to Config.Srs.FIRST_HARD_SUCCESS_EASE
            SrsGrade.Failure, SrsGrade.TotalFailure ->
                Config.Srs.FIRST_FAILURE_INTERVAL_DAYS to Config.Srs.FIRST_FAILURE_EASE

            SrsGrade.Pass -> error("A problem is studied until it is solved: its first attempt cannot be skipped")
        }
        return SrsCard(
            userTsumegoId = userTsumegoId,
            status = SrsStatus.Active,
            intervalDays = intervalDays,
            dueDay = today.plusDays(intervalDays),
            ease = ease,
            lapses = 0,
            lastReviewDay = today,
        )
    }

    override fun review(card: SrsCard, grade: SrsGrade, today: LocalDate): SrsCard {
        if (grade == SrsGrade.Pass) return card.copy(dueDay = today.plusDays(1))

        val interval = card.intervalDays.toDouble()
        val daysLate = max(0, card.lastReviewDay.daysUntil(today) - card.intervalDays)
        val (newInterval, easeChange) = when (grade) {
            SrsGrade.Success ->
                (interval + daysLate / 2.0) * card.ease to Config.Srs.SUCCESS_EASE_BONUS

            SrsGrade.HardSuccess ->
                interval * Config.Srs.HARD_INTERVAL_FACTOR to -Config.Srs.HARD_EASE_PENALTY

            SrsGrade.Failure ->
                interval * Config.Srs.FAILURE_INTERVAL_FACTOR to -Config.Srs.FAILURE_EASE_PENALTY

            SrsGrade.TotalFailure -> 1.0 to -Config.Srs.TOTAL_FAILURE_EASE_PENALTY
            SrsGrade.Pass -> error("Handled above")
        }

        val isSuccess = grade == SrsGrade.Success || grade == SrsGrade.HardSuccess
        // A success always pushes the next review further than the current interval
        val minInterval = if (isSuccess) card.intervalDays + 1 else 1
        val intervalDays = max(minInterval, fuzz(newInterval.roundToInt()))

        return card.copy(
            status = if (intervalDays >= Config.Srs.LEARNED_INTERVAL_DAYS) SrsStatus.Learned else SrsStatus.Active,
            intervalDays = intervalDays,
            dueDay = today.plusDays(intervalDays),
            ease = max(Config.Srs.MIN_EASE, card.ease + easeChange),
            lapses = if (isSuccess) card.lapses else card.lapses + 1,
            lastReviewDay = today,
        )
    }

    /** Logarithmic: each review moves the bar by a similar step (1 day: 0, 10 days: ~50%, 90 days: 1). */
    override fun assimilation(status: SrsStatus, intervalDays: Int): Float = when (status) {
        SrsStatus.Learned, SrsStatus.Known -> 1f
        SrsStatus.Active -> (ln(intervalDays.toDouble()) / ln(Config.Srs.LEARNED_INTERVAL_DAYS.toDouble()))
            .toFloat()
            .coerceIn(0f, 1f)
    }
}

private fun LocalDate.plusDays(days: Int): LocalDate = plus(days, DateTimeUnit.DAY)

private fun randomFuzz(intervalDays: Int): Int {
    if (intervalDays < Config.Srs.FUZZ_MIN_INTERVAL_DAYS) return intervalDays
    val delta = intervalDays * Config.Srs.FUZZ_RATIO * Random.nextDouble(-1.0, 1.0)
    return intervalDays + delta.roundToInt()
}
