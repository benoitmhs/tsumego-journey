package com.mrsanglier.tsumegohero.collection.list

import androidx.compose.runtime.Immutable
import com.mrsanglier.tsumegohero.collection.common.StudyModeBadgeState
import com.mrsanglier.tsumegohero.coreui.componants.text.TextSpec

/** @property collections null while loading */
@Immutable
internal data class CollectionListViewModelState(
    val collections: List<CollectionItemState>? = null,
    val isEditMode: Boolean = false,
)

@Immutable
internal data class CollectionItemState(
    val id: String,
    val name: TextSpec,
    val problemCount: TextSpec,
    /** null when the collection is not studied */
    val studyBadge: StudyModeBadgeState?,
    /** Starts the training on the studied collection, null when the collection is empty */
    val onPlay: (() -> Unit)?,
    /** null in edit mode: the collection can only be deleted */
    val onClick: (() -> Unit)?,
    /** null in edit mode: a long click enters the edit mode */
    val onLongClick: (() -> Unit)?,
    val onDelete: () -> Unit,
)
