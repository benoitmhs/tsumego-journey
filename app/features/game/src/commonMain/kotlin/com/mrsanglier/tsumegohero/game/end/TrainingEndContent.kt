package com.mrsanglier.tsumegohero.game.end

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.mrsanglier.tsumegohero.coreui.componants.icon.Content
import com.mrsanglier.tsumegohero.coreui.componants.icon.IconSize
import com.mrsanglier.tsumegohero.coreui.componants.text.THText
import com.mrsanglier.tsumegohero.coreui.theme.THTheme

@Composable
fun TrainingEndContent(
    state: TrainingEndState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(THTheme.spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.weight(1f))

        state.icon.Content(
            iconSize = IconSize.Large,
            tint = THTheme.colors.contentTint,
        )

        THText(
            text = state.title,
            style = THTheme.typography.header100,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = THTheme.spacing.large),
        )

        THText(
            text = state.message,
            style = THTheme.typography.content200,
            color = THTheme.colors.contentSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = THTheme.spacing.medium),
        )

        Spacer(modifier = Modifier.weight(1f))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(THTheme.spacing.medium),
        ) {
            state.buttons.forEach { button ->
                button.Content(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
