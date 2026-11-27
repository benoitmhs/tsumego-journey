package com.mrsanglier.tsumegohero.game.training

import androidx.compose.runtime.Immutable
import com.mrsanglier.tsumegohero.coreui.componants.text.TextSpec
import com.mrsanglier.tsumegohero.game.end.TrainingEndState
import com.mrsanglier.tsumegohero.game.game.section.BoardUiState
import com.mrsanglier.tsumegohero.game.game.section.GameActionState

/**
 * @property title study mode, or ranking
 * @property subtitle where the problem comes from: the collection, or the ranking rank
 * @property end replaces the board when the session is over
 */
@Immutable
internal data class TrainingViewModelState(
    val title: TextSpec,
    val subtitle: TextSpec?,
    val boardState: BoardUiState,
    val gameActionState: GameActionState,
    val end: TrainingEndState? = null,
)
