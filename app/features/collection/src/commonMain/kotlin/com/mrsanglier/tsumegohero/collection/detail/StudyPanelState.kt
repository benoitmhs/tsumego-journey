package com.mrsanglier.tsumegohero.collection.detail

import androidx.compose.runtime.Immutable
import com.mrsanglier.tsumegohero.collection.common.StudyModeBadgeState

/** @property canStart false when the collection is empty */
@Immutable
internal data class StudyPanelState(
    val badge: StudyModeBadgeState,
    /** Average of the mastered and started shares of the problems */
    val progressPercent: Int,
    val canStart: Boolean,
)
