package com.mrsanglier.tsumegohero.collection.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mrsanglier.tsumegohero.coreui.componants.icon.Content
import com.mrsanglier.tsumegohero.coreui.componants.icon.IconSize
import com.mrsanglier.tsumegohero.coreui.componants.progressbar.THCircularProgressBadge
import com.mrsanglier.tsumegohero.coreui.extension.model.icon
import com.mrsanglier.tsumegohero.coreui.extension.model.tintColor

/** Icon of the study mode surrounded by the study progress of the collection. */
@Composable
internal fun StudyModeBadge(state: StudyModeBadgeState, modifier: Modifier = Modifier) {
    THCircularProgressBadge(
        progress = state.masteredRatio,
        secondaryProgress = state.startedRatio,
        color = state.mode.tintColor(),
        modifier = modifier,
    ) {
        state.mode.icon().Content(
            iconSize = IconSize.Regular,
            tint = state.mode.tintColor(),
        )
    }
}
