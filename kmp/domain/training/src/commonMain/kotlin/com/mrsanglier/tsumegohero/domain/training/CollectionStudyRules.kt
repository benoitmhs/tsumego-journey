package com.mrsanglier.tsumegohero.domain.training

import com.mrsanglier.tsumegohero.data.model.collection.TsumegoCollectionSummary
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.training.CollectionProgressCount
import com.mrsanglier.tsumegohero.data.model.training.CollectionStudiedCount
import com.mrsanglier.tsumegohero.data.model.training.SrsStatus
import com.mrsanglier.tsumegohero.domain.training.model.CollectionStudy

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
     * @param studiedCounts spaced repetition cards of this collection, by status
     */
    fun study(
        summary: TsumegoCollectionSummary,
        progressCounts: List<CollectionProgressCount>,
        studiedCounts: List<CollectionStudiedCount>,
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

        return CollectionStudy(
            collectionId = collection.id,
            mode = mode,
            startedAt = startedAt,
            problemCount = summary.problemCount,
            completedCount = completedCount,
            masteredCount = masteredCount,
            inProgressCount = inProgressCount,
            hasProgress = masteredCount + inProgressCount > 0,
        )
    }

    /** Collections to study in [mode], first started first. Finished and empty collections are left out. */
    fun pile(mode: TrainingMode, studies: Collection<CollectionStudy>): List<CollectionStudy> =
        studies
            .filter { it.mode == mode && it.problemCount > 0 && !it.isFinished }
            .sortedBy { it.startedAt }
}
