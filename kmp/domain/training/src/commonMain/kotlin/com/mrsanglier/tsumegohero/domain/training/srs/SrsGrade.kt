package com.mrsanglier.tsumegohero.domain.training.srs

import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.domain.common.Config

/** Grade of a reflex attempt, independent of the scheduling algorithm. */
enum class SrsGrade {
    /** Failure out of time: --- */
    TotalFailure,

    /** Failure: - */
    Failure,

    /** Skipped: back tomorrow, nothing else changes */
    Pass,

    /** Success out of time: + */
    HardSuccess,

    /** Success: +++ */
    Success,
    ;

    companion object {
        /** [resolutionTimeMs] is measured up to the move ending the problem (the wrong one on a failure). */
        fun of(result: Attempt.Result, resolutionTimeMs: Long): SrsGrade {
            val isInTime = resolutionTimeMs <= Config.Srs.TIME_LIMIT.inWholeMilliseconds
            return when (result) {
                Attempt.Result.Success -> if (isInTime) Success else HardSuccess
                Attempt.Result.Failure -> if (isInTime) Failure else TotalFailure
                Attempt.Result.Skip -> Pass
            }
        }
    }
}
