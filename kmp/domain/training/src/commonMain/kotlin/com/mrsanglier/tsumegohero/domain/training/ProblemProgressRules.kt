package com.mrsanglier.tsumegohero.domain.training

import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.training.ProblemProgress
import com.mrsanglier.tsumegohero.domain.common.Config
import kotlin.time.Instant

object ProblemProgressRules {

    /**
     * Progress of a problem after an attempt. A failure resets the successes in a row, a skip keeps them.
     * In precision, a success out of time neither counts as a success nor as a failure: only the attempt date moves.
     */
    @Suppress("LongParameterList")
    fun afterAttempt(
        mode: TrainingMode,
        userTsumegoId: String,
        previous: ProblemProgress?,
        result: Attempt.Result,
        resolutionTimeMs: Long,
        date: Instant,
    ): ProblemProgress {
        val previousSuccess = previous?.consecutiveSuccess ?: 0
        val consecutiveSuccess = when (mode) {
            TrainingMode.Flash -> error("Reflex problems are tracked by spaced repetition")
            TrainingMode.Classical -> when {
                result == Attempt.Result.Failure -> 0
                result == Attempt.Result.Skip -> previousSuccess
                resolutionTimeMs > Config.Game.CLASSICAL_TIME.inWholeMilliseconds -> previousSuccess
                else -> minOf(previousSuccess + 1, CollectionStudyRules.PRECISION_SUCCESS_TO_VALIDATE)
            }

            TrainingMode.Difficult -> when (result) {
                Attempt.Result.Success -> minOf(previousSuccess + 1, CollectionStudyRules.DEPTH_SUCCESS_TO_VALIDATE)
                Attempt.Result.Failure -> 0
                Attempt.Result.Skip -> previousSuccess
            }
        }

        return ProblemProgress(
            mode = mode,
            userTsumegoId = userTsumegoId,
            consecutiveSuccess = consecutiveSuccess,
            lastResult = result,
            lastAttemptAt = date,
        )
    }
}
