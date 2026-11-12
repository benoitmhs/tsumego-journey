package com.mrsanglier.tsumegohero.collection.common

import androidx.compose.runtime.Immutable
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.training.model.CollectionStudy

/**
 * @property masteredRatio share of mastered problems, drawn in the mode color
 * @property startedRatio share of started problems (mastered included), drawn lighter below
 */
@Immutable
internal data class StudyModeBadgeState(
    val mode: TrainingMode,
    val masteredRatio: Float,
    val startedRatio: Float,
) {
    companion object {
        fun of(study: CollectionStudy): StudyModeBadgeState = StudyModeBadgeState(
            mode = study.mode,
            masteredRatio = study.masteredRatio,
            startedRatio = study.startedRatio,
        )

        fun empty(mode: TrainingMode): StudyModeBadgeState =
            StudyModeBadgeState(mode = mode, masteredRatio = 0f, startedRatio = 0f)
    }
}
