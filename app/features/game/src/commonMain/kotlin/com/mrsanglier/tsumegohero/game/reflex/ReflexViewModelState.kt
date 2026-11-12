package com.mrsanglier.tsumegohero.game.reflex

import androidx.compose.runtime.Immutable
import com.mrsanglier.tsumegohero.coreui.componants.text.TextSpec
import com.mrsanglier.tsumegohero.game.end.TrainingEndState
import com.mrsanglier.tsumegohero.game.game.section.BoardUiState
import com.mrsanglier.tsumegohero.game.game.section.GameActionState
import com.mrsanglier.tsumegohero.game.training.composable.CurrentDailyObjectiveProgressState

/**
 * @property subtitle name of the studied collection
 * @property end replaces the board when the session is over
 */
@Immutable
internal data class ReflexViewModelState(
    val title: TextSpec,
    val subtitle: TextSpec?,
    val dailyObjectiveProgress: CurrentDailyObjectiveProgressState,
    val boardState: BoardUiState,
    val gameActionState: GameActionState,
    /** Shown under the board after a review result */
    val learningProgress: LearningProgressState? = null,
    val end: TrainingEndState? = null,
)
