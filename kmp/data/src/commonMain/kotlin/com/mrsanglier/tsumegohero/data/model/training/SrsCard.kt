package com.mrsanglier.tsumegohero.data.model.training

import kotlinx.datetime.LocalDate

/**
 * Spaced repetition card of a reflex problem. A user problem without card has never been studied.
 *
 * @property intervalDays current repetition interval, the assimilation level is derived from it
 * @property dueDay next review day, in the user's time zone
 */
data class SrsCard(
    val userTsumegoId: String,
    val status: SrsStatus,
    val intervalDays: Int,
    val dueDay: LocalDate,
)

enum class SrsStatus {
    /** In the review pile. */
    Active,

    /** Interval long enough: considered learned, out of the review pile. */
    Learned,

    /** Marked as already known during study: never reviewed nor studied again. */
    Known,
}
