package com.mrsanglier.tsumegohero.coreui.componants.progressbar

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mrsanglier.tsumegohero.coreui.theme.THTheme

/**
 * [content] (usually an icon) surrounded by a circular progress ring of two overlapping segments:
 * [progress] in [color] drawn over [secondaryProgress] in [secondaryColor]. Both are between 0 and 1.
 */
@Composable
fun THCircularProgressBadge(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    secondaryProgress: Float = 0f,
    secondaryColor: Color = color.copy(alpha = SecondaryAlpha),
    size: Dp = 40.dp,
    strokeWidth: Dp = 3.dp,
    trackColor: Color = THTheme.colors.surface2,
    content: @Composable BoxScope.() -> Unit,
) {
    val animatedProgress by animateFloatAsState(progress.coerceIn(0f, 1f))
    val animatedSecondaryProgress by animateFloatAsState(secondaryProgress.coerceIn(0f, 1f))

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            progress = { animatedSecondaryProgress },
            modifier = Modifier.size(size),
            color = secondaryColor,
            strokeWidth = strokeWidth,
            trackColor = trackColor,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
        )
        CircularProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier.size(size),
            color = color,
            strokeWidth = strokeWidth,
            trackColor = Color.Transparent,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
        )
        content()
    }
}

private const val SecondaryAlpha: Float = 0.4f
