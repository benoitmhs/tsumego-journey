package com.mrsanglier.tsumegohero.dashboard.screens.home.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.mrsanglier.tsumegohero.app.coreui.resources.home_objective_done
import com.mrsanglier.tsumegohero.app.coreui.resources.home_objective_title
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_arrow_forward
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_check
import com.mrsanglier.tsumegohero.coreui.componants.cellobjective.ObjectiveProgressBar
import com.mrsanglier.tsumegohero.coreui.componants.icon.Content
import com.mrsanglier.tsumegohero.coreui.componants.icon.IconSize
import com.mrsanglier.tsumegohero.coreui.componants.icon.IconSpec
import com.mrsanglier.tsumegohero.coreui.componants.text.THText
import com.mrsanglier.tsumegohero.coreui.componants.text.TextSpec
import com.mrsanglier.tsumegohero.coreui.extension.model.mapToColor
import com.mrsanglier.tsumegohero.coreui.extension.thCard
import com.mrsanglier.tsumegohero.coreui.extension.thClickable
import com.mrsanglier.tsumegohero.coreui.extension.toIconSpec
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.resources.THDrawable
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.coreui.theme.THTheme
import com.mrsanglier.tsumegohero.data.model.game.Attempt

/**
 * Study mode card of the home screen: mode, current collection and daily objective.
 *
 * @property collection current collection and its progress, or what to do without one
 * @property details mastered and in progress problems of the collection
 * @property dueReviews reflex reviews waiting today
 */
@Immutable
internal data class TrainingCardState(
    val title: TextSpec,
    val icon: IconSpec,
    val collection: TextSpec,
    val details: TextSpec?,
    val dueReviews: TextSpec?,
    val objectiveAttempts: List<Attempt.Result?>,
    val onClick: () -> Unit,
) {
    @Composable
    fun Content(modifier: Modifier = Modifier) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .thCard()
                .thClickable(onClick)
                .padding(THTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(THTheme.spacing.medium),
        ) {
            CardTitle(title = title, icon = icon)
            CollectionInfo()
            DailyObjective(objectiveAttempts)
        }
    }

    @Composable
    private fun CollectionInfo() {
        Column(verticalArrangement = Arrangement.spacedBy(THTheme.spacing.xtiny)) {
            THText(
                text = collection,
                style = THTheme.typography.content100Semibold,
                color = THTheme.colors.content,
                maxLines = 1,
            )
            details?.let {
                THText(text = it, style = THTheme.typography.content100, color = THTheme.colors.contentSecondary)
            }
            dueReviews?.let {
                THText(text = it, style = THTheme.typography.content100, color = THTheme.colors.contentTint)
            }
        }
    }
}

@Composable
internal fun CardTitle(
    title: TextSpec,
    icon: IconSpec,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(THTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon.Content(iconSize = IconSize.Regular)
        THText(text = title, style = THTheme.typography.title100, modifier = Modifier.weight(1f))
        trailing()
        THDrawable.ic_arrow_forward.toIconSpec { THTheme.colors.content }.Content(iconSize = IconSize.Small)
    }
}

@Composable
private fun DailyObjective(attempts: List<Attempt.Result?>) {
    if (attempts.none { it == null }) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(THTheme.spacing.tiny),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            THDrawable.ic_check.toIconSpec { THTheme.colors.detailGreen }.Content(iconSize = IconSize.Small)
            THText(
                text = THString.home_objective_done.toTextSpec(),
                style = THTheme.typography.content50Semibold,
                color = THTheme.colors.detailGreen,
            )
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(THTheme.spacing.tiny)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
        ) {
            THText(
                text = THString.home_objective_title.toTextSpec(),
                style = THTheme.typography.content50Semibold,
                color = THTheme.colors.contentSecondary,
                modifier = Modifier.weight(1f),
            )
            THText(
                text = attempts.count { it != null }.toString().toTextSpec(),
                style = THTheme.typography.content100Semibold,
            )
            THText(
                text = "/${attempts.size}".toTextSpec(),
                style = THTheme.typography.content50Semibold,
                color = THTheme.colors.contentSecondary,
            )
        }
        ObjectiveProgressBar(
            attempts = attempts.mapToColor(),
            animateAttemptIndex = null,
            progress = 1f,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
