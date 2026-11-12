package com.mrsanglier.tsumegohero.game.training

import androidx.compose.runtime.Immutable
import com.mrsanglier.tsumegohero.coreui.componants.text.TextSpec
import com.mrsanglier.tsumegohero.game.end.TrainingEndState
import com.mrsanglier.tsumegohero.game.game.section.BoardUiState
import com.mrsanglier.tsumegohero.game.game.section.GameActionState
import com.mrsanglier.tsumegohero.game.training.composable.CurrentDailyObjectiveProgressState

/**
 * @property subtitle where the problem comes from: the collection, or the mode and rank of the bundled database
 * @property end replaces the board when the session is over
 */
@Immutable
internal data class TrainingViewModelState(
    val title: TextSpec,
    val subtitle: TextSpec?,
    val currentDailyObectiveProgress: CurrentDailyObjectiveProgressState,
    val boardState: BoardUiState,
    val gameActionState: GameActionState,
    val end: TrainingEndState? = null,
)
