package com.mrsanglier.tsumegohero.data.model.training

import kotlinx.datetime.LocalDate

/**
 * Spaced repetition card of a reflex problem. A user problem without card has never been studied.
 *
 * @property intervalDays current repetition interval, the assimilation level is derived from it
 * @property dueDay next review day, in the user's time zone
 * @property ease interval multiplier of a success (SM-2 ease factor)
 * @property lapses failures in review since the card was created
 * @property lastReviewDay day of the last review (or of the study), to measure a late review
 */
data class SrsCard(
    val userTsumegoId: String,
    val status: SrsStatus,
    val intervalDays: Int,
    val dueDay: LocalDate,
    val ease: Double,
    val lapses: Int,
    val lastReviewDay: LocalDate,
)

enum class SrsStatus {
    /** In the review pile. */
    Active,

    /** Interval long enough: considered learned, out of the review pile for good. */
    Learned,

    /** Marked as already known during study: never reviewed nor studied again. */
    Known,
}
