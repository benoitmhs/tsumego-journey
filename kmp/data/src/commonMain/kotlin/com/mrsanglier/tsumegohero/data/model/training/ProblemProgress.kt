package com.mrsanglier.tsumegohero.data.model.training

import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import kotlinx.datetime.LocalDate

/**
 * Repetition state of a user problem in a training mode. No progress means the problem was never done.
 *
 * @property consecutiveSuccess successes in a row, reset to 0 by a failure
 * @property lastAttemptDay day of the last counted attempt, in the user's time zone
 */
data class ProblemProgress(
    val mode: TrainingMode,
    val userTsumegoId: String,
    val consecutiveSuccess: Int,
    val lastResult: Attempt.Result,
    val lastAttemptDay: LocalDate,
)
