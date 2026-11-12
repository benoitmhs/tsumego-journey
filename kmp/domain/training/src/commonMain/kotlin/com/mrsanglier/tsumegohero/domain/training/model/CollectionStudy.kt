package com.mrsanglier.tsumegohero.domain.training.model

import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import kotlin.time.Instant

/**
 * Study state of a collection in its training mode.
 *
 * @property completedCount problems done in the mode: validated (precision), succeeded (depth), studied (reflex).
 * The collection is finished when they all are.
 * @property masteredCount problems mastered: validated (precision), succeeded (depth), learned or known (reflex)
 * @property inProgressCount problems started but not mastered yet
 * @property hasProgress some progress exists in the mode: changing the mode would lose it
 */
data class CollectionStudy(
    val collectionId: String,
    val mode: TrainingMode,
    val startedAt: Instant,
    val problemCount: Int,
    val completedCount: Int,
    val masteredCount: Int,
    val inProgressCount: Int,
    val hasProgress: Boolean,
) {
    /** An empty collection is not finished: there is nothing to study yet. */
    val isFinished: Boolean
        get() = problemCount > 0 && completedCount >= problemCount

    /** Share of mastered problems, between 0 and 1. */
    val masteredRatio: Float
        get() = ratio(masteredCount)

    /** Share of started problems (mastered included), between 0 and 1. */
    val startedRatio: Float
        get() = ratio(masteredCount + inProgressCount)

    /** Average of the mastered and started shares, between 0 and 1. */
    val progress: Float
        get() = (masteredRatio + startedRatio) / 2f

    private fun ratio(count: Int): Float =
        if (problemCount == 0) 0f else (count.toFloat() / problemCount).coerceIn(0f, 1f)
}
