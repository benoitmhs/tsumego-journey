package com.mrsanglier.tsumegohero.domain.training

import com.mrsanglier.tsumegohero.data.model.collection.TsumegoCollectionSummary
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.training.CollectionProgressCount
import com.mrsanglier.tsumegohero.data.model.training.CollectionStudiedCount
import com.mrsanglier.tsumegohero.data.model.training.ProblemProgress
import com.mrsanglier.tsumegohero.data.model.training.SrsCard
import com.mrsanglier.tsumegohero.data.model.training.SrsStatus
import com.mrsanglier.tsumegohero.domain.training.model.CollectionStudy
import com.mrsanglier.tsumegohero.domain.training.model.ProblemStudy

object CollectionStudyRules {

    /** Successes in a row needed to validate a problem in precision. */
    const val PRECISION_SUCCESS_TO_VALIDATE: Int = 2

    /** A depth problem is done once succeeded. */
    const val DEPTH_SUCCESS_TO_VALIDATE: Int = 1

    /** Whether a problem with [consecutiveSuccess] in [mode] is done for good (reflex relies on cards instead). */
    fun isCompleted(mode: TrainingMode, consecutiveSuccess: Int): Boolean = when (mode) {
        TrainingMode.Flash -> false
        TrainingMode.Classical -> consecutiveSuccess >= PRECISION_SUCCESS_TO_VALIDATE
        TrainingMode.Difficult -> consecutiveSuccess >= DEPTH_SUCCESS_TO_VALIDATE
    }

    /**
     * Study state of the collection, null when it is not studied.
     *
     * @param progressCounts progress counts of this collection, all modes
     * @param studiedCounts spaced repetition cards of this collection, by status and interval
     * @param assimilation assimilation level of a reflex card, between 0 and 1
     */
    fun study(
        summary: TsumegoCollectionSummary,
        progressCounts: List<CollectionProgressCount>,
        studiedCounts: List<CollectionStudiedCount>,
        assimilation: (status: SrsStatus, intervalDays: Int) -> Float,
    ): CollectionStudy? {
        val collection = summary.collection
        val mode = collection.trainingMode
        val startedAt = collection.studyStartedAt
        if (mode == null || startedAt == null) return null
        val modeCounts = progressCounts.filter { it.mode == mode }

        val completedCount: Int
        val masteredCount: Int
        val inProgressCount: Int
        if (mode == TrainingMode.Flash) {
            completedCount = studiedCounts.sumOf { it.count }
            masteredCount = studiedCounts.filter { it.status != SrsStatus.Active }.sumOf { it.count }
            inProgressCount = completedCount - masteredCount
        } else {
            completedCount = modeCounts.filter { isCompleted(mode, it.consecutiveSuccess) }.sumOf { it.count }
            masteredCount = completedCount
            inProgressCount = modeCounts.sumOf { it.count } - completedCount
        }

        val problemCount = summary.problemCount
        val progress = if (problemCount == 0) {
            0f
        } else {
            when (mode) {
                TrainingMode.Flash ->
                    studiedCounts.sumOf { assimilation(it.status, it.intervalDays).toDouble() * it.count } /
                        problemCount

                // Successes before a failure do not count: the failure resets the successes in a row
                TrainingMode.Classical ->
                    modeCounts.sumOf { minOf(it.consecutiveSuccess, PRECISION_SUCCESS_TO_VALIDATE) * it.count }
                        .toDouble() / (problemCount * PRECISION_SUCCESS_TO_VALIDATE)

                TrainingMode.Difficult -> (masteredCount + (masteredCount + inProgressCount)).toDouble() /
                    (2 * problemCount)
            }.toFloat().coerceIn(0f, 1f)
        }

        return CollectionStudy(
            collectionId = collection.id,
            mode = mode,
            startedAt = startedAt,
            problemCount = problemCount,
            completedCount = completedCount,
            masteredCount = masteredCount,
            inProgressCount = inProgressCount,
            hasProgress = masteredCount + inProgressCount > 0,
            progress = progress,
        )
    }

    /** Study state of a problem of a collection studied in reflex, null when it was never studied. */
    fun problemStudy(card: SrsCard?, assimilation: Float): ProblemStudy? = when {
        card == null -> null
        card.status != SrsStatus.Active -> ProblemStudy.Mastered
        else -> ProblemStudy.Assimilation(assimilation)
    }

    /** Study state of a problem of a collection studied in precision, null when it was never done. */
    fun problemStudy(progress: ProblemProgress?): ProblemStudy? = when {
        progress == null -> null
        progress.consecutiveSuccess >= PRECISION_SUCCESS_TO_VALIDATE -> ProblemStudy.Mastered
        else -> ProblemStudy.Series(
            successCount = progress.consecutiveSuccess,
            requiredCount = PRECISION_SUCCESS_TO_VALIDATE,
            isFailed = progress.consecutiveSuccess == 0 && progress.lastResult == Attempt.Result.Failure,
        )
    }

    /** Collections to study in [mode], first started first. Finished and empty collections are left out. */
    fun pile(mode: TrainingMode, studies: Collection<CollectionStudy>): List<CollectionStudy> =
        studies
            .filter { it.mode == mode && it.problemCount > 0 && !it.isFinished }
            .sortedBy { it.startedAt }
}
