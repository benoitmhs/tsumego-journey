package com.mrsanglier.tsumegohero.domain.training.srs

import com.mrsanglier.tsumegohero.data.model.training.SrsCard
import kotlinx.datetime.LocalDate

/**
 * Scheduling algorithm of the spaced repetition. Study and review flows only go through this interface,
 * so the algorithm can be replaced (e.g. by FSRS) without touching them.
 */
interface SrsSchedulerDelegate {
    /** Card created at the end of the study, from the grade of the first attempt. */
    fun firstCard(userTsumegoId: String, firstGrade: SrsGrade, today: LocalDate): SrsCard

    /** Card after a review: next due day, learned or not. */
    fun review(card: SrsCard, grade: SrsGrade, today: LocalDate): SrsCard

    /** Assimilation level between 0 and 1, shown under the board after a review. */
    fun assimilation(card: SrsCard): Float
}
