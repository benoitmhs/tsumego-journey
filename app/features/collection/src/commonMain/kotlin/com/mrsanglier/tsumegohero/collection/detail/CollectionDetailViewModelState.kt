package com.mrsanglier.tsumegohero.collection.detail

import androidx.compose.runtime.Immutable
import com.mrsanglier.tsumegohero.coreui.componants.text.TextSpec
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.game.game.section.BoardUiState

/** @property problems null while loading */
@Immutable
internal data class CollectionDetailViewModelState(
    val title: TextSpec? = null,
    val problems: List<TsumegoGridItemState>? = null,
    val isEditMode: Boolean = false,
    /** Collection name being edited in the top bar (edit mode only) */
    val editedName: String? = null,
    /** null when the collection is not studied */
    val studyPanel: StudyPanelState? = null,
)

@Immutable
internal data class TsumegoGridItemState(
    val id: String,
    val title: TextSpec,
    val difficulty: TextSpec?,
    val boardUiState: BoardUiState,
    /** Failed again and again in reflex review */
    val isLeech: Boolean = false,
    /** null when the problem was never done, the collection is not studied or in edit mode */
    val study: ProblemStudyUiState? = null,
)

@Immutable
internal sealed interface ProblemStudyUiState {
    val mode: TrainingMode

    /** Learned or known (reflex), validated (precision) */
    data class Mastered(override val mode: TrainingMode) : ProblemStudyUiState

    /** Reflex assimilation level, between 0 and 1 */
    data class Assimilation(override val mode: TrainingMode, val ratio: Float) : ProblemStudyUiState

    /** Precision successes in a row, one slot per success required */
    data class Series(override val mode: TrainingMode, val slots: List<SeriesSlot>) : ProblemStudyUiState

    enum class SeriesSlot { Success, Failure, Pending }
}
