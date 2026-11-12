package com.mrsanglier.tsumegohero.domain.training

import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.training.ProblemProgress
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** Outcome of the search of the next problem to play in a collection. */
sealed interface CollectionSelection {
    data class Next(val userTsumegoId: String) : CollectionSelection

    /** Every problem is done for good in the mode. */
    data object Finished : CollectionSelection

    /** Problems remain, but none can be played again today (precision only). */
    data object NothingToday : CollectionSelection

    /** No problem in the collection. */
    data object Empty : CollectionSelection
}

object CollectionProblemSelector {

    /**
     * Next problem of a collection studied in precision or depth:
     * never done first, then failed ones, then (precision) the ones succeeded once.
     * Equal priorities: least recently attempted first, never done ones in display order.
     * In precision, a problem attempted today waits for tomorrow.
     *
     * @param problemIds problems of the collection, in display order
     * @param progress progress of the collection in [mode], by problem id
     */
    fun select(
        mode: TrainingMode,
        problemIds: List<String>,
        progress: Map<String, ProblemProgress>,
        today: LocalDate,
        timeZone: TimeZone,
    ): CollectionSelection {
        require(mode != TrainingMode.Flash) { "Reflex problems are picked by spaced repetition" }

        val remaining = problemIds.filterNot { id ->
            progress[id]?.let { CollectionStudyRules.isCompleted(mode, it.consecutiveSuccess) } == true
        }
        return when {
            problemIds.isEmpty() -> CollectionSelection.Empty
            remaining.isEmpty() -> CollectionSelection.Finished
            else -> nextPlayable(mode, remaining, progress, today, timeZone)
                ?.let(CollectionSelection::Next)
                ?: CollectionSelection.NothingToday
        }
    }

    private fun nextPlayable(
        mode: TrainingMode,
        remaining: List<String>,
        progress: Map<String, ProblemProgress>,
        today: LocalDate,
        timeZone: TimeZone,
    ): String? =
        remaining
            .filter { id ->
                val lastAttemptDay = progress[id]?.lastAttemptAt?.toLocalDateTime(timeZone)?.date
                mode != TrainingMode.Classical || lastAttemptDay == null || lastAttemptDay < today
            }
            // Stable sort: never done problems keep the display order
            .sortedWith(
                compareBy<String> { id -> progress[id]?.let { 1 + it.consecutiveSuccess } ?: 0 }
                    .thenBy { id -> progress[id]?.lastAttemptAt },
            )
            .firstOrNull()
}
