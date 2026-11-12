package com.mrsanglier.tsumegohero.domain.training.model

/**
 * Outcome of a reflex review, for the assimilation bar under the board.
 * @property previousAssimilation and [assimilation] are between 0 and 1
 */
data class SrsReview(
    val previousAssimilation: Float,
    val assimilation: Float,
    val isLearned: Boolean,
    val isLeech: Boolean,
)
