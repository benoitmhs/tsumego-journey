package com.mrsanglier.tsumegohero.game.reflex

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.mrsanglier.tsumegohero.app.coreui.resources.reflex_learned
import com.mrsanglier.tsumegohero.app.coreui.resources.reflex_learningProgress
import com.mrsanglier.tsumegohero.app.coreui.resources.reflex_leech
import com.mrsanglier.tsumegohero.coreui.componants.text.THText
import com.mrsanglier.tsumegohero.coreui.extension.model.tintColor
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.coreui.theme.THTheme
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import kotlin.math.roundToInt

@Composable
internal fun LearningProgressBar(
    state: LearningProgressState,
    modifier: Modifier = Modifier,
) {
    val progress = remember(state) { Animatable(state.previous) }
    LaunchedEffect(state) {
        progress.animateTo(state.current, animationSpec = tween(durationMillis = AnimationDurationMs))
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(THTheme.spacing.small),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(THTheme.spacing.small)) {
            THText(
                text = THString.reflex_learningProgress.toTextSpec(),
                style = THTheme.typography.content100Semibold,
                modifier = Modifier.weight(1f),
            )
            THText(
                text = "${(progress.value * 100).roundToInt()} %".toTextSpec(),
                style = THTheme.typography.content100Semibold,
                color = THTheme.colors.contentSecondary,
            )
        }

        LinearProgressIndicator(
            progress = { progress.value },
            color = TrainingMode.Flash.tintColor(),
            trackColor = THTheme.colors.surface2,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(THTheme.spacing.small),
        )

        when {
            state.isLearned -> THText(
                text = THString.reflex_learned.toTextSpec(),
                style = THTheme.typography.content100,
                color = THTheme.colors.contentTint,
            )

            state.isLeech -> THText(
                text = THString.reflex_leech.toTextSpec(),
                style = THTheme.typography.content100,
                color = THTheme.colors.contentCritical,
            )
        }
    }
}

private const val AnimationDurationMs: Int = 800
