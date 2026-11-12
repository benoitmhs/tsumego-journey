package com.mrsanglier.tsumegohero.collection.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_study_header
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_play
import com.mrsanglier.tsumegohero.collection.common.StudyModeBadge
import com.mrsanglier.tsumegohero.coreui.componants.button.ButtonStatus
import com.mrsanglier.tsumegohero.coreui.componants.button.ButtonStyle
import com.mrsanglier.tsumegohero.coreui.componants.button.THButton
import com.mrsanglier.tsumegohero.coreui.componants.text.THText
import com.mrsanglier.tsumegohero.coreui.extension.model.label
import com.mrsanglier.tsumegohero.coreui.extension.toIconSpec
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.resources.THDrawable
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.coreui.theme.THTheme

/** Persistent (non modal) sheet of a studied collection: mode, progress and start action. */
@Composable
internal fun StudyPanel(
    state: StudyPanelState,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(THTheme.spacing.medium, THTheme.shape.bottomSheet)
            .clip(THTheme.shape.bottomSheet)
            .background(THTheme.colors.surface1)
            .navigationBarsPadding()
            .padding(THTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(THTheme.spacing.medium),
    ) {
        THText(
            text = THString.collection_study_header.toTextSpec(state.badge.mode.label()),
            style = THTheme.typography.title100,
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(THTheme.spacing.medium),
        ) {
            StudyModeBadge(state = state.badge)
            THText(
                // The percent sign needs no translation, and resource formatting may not unescape "%%"
                text = "${state.progressPercent} %".toTextSpec(),
                style = THTheme.typography.content200,
                color = THTheme.colors.contentSecondary,
                modifier = Modifier.weight(1f),
            )
            THButton(
                text = null,
                icon = THDrawable.ic_play.toIconSpec(),
                onClick = onStart,
                status = if (state.canStart) ButtonStatus.Enabled else ButtonStatus.Disabled,
                style = ButtonStyle.Primary,
            )
        }
    }
}
