package com.mrsanglier.tsumegohero.game.training.composable

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.mrsanglier.tsumegohero.coreui.componants.cellobjective.CellObjective
import com.mrsanglier.tsumegohero.coreui.componants.icon.IconSpec
import com.mrsanglier.tsumegohero.coreui.componants.text.TextSpec
import com.mrsanglier.tsumegohero.coreui.componants.topbanner.THTopBannerState
import com.mrsanglier.tsumegohero.coreui.componants.topbanner.TopBannerManager
import com.mrsanglier.tsumegohero.coreui.extension.model.icon
import com.mrsanglier.tsumegohero.coreui.extension.model.label
import com.mrsanglier.tsumegohero.coreui.extension.model.mapToColor
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.theme.THTheme
import com.mrsanglier.tsumegohero.coreui.utils.ComposeProvider
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode

@Composable
private fun ObjectiveProgressTopBanner(
    title: TextSpec,
    icon: IconSpec,
    attempts: List<ComposeProvider<Color>?>,
    currentAttemptIndex: Int?,
    doneText: TextSpec,
    totalText: TextSpec,
    modifier: Modifier = Modifier,
) {
    CellObjective(
        title = title,
        icon = icon,
        trailingIcon = null,
        attempts = attempts,
        doneText = doneText,
        totalText = totalText,
        animateAttemptIndex = currentAttemptIndex,
        modifier = modifier
            .fillMaxWidth()
            .padding(THTheme.spacing.large),
    )
}

data class ObjectiveProgressTopBannerState(
    val attempts: List<Attempt.Result?>,
    val trainingMode: TrainingMode,
) : THTopBannerState {
    @Composable
    override fun Content() {
        ObjectiveProgressTopBanner(
            title = trainingMode.label(),
            icon = trainingMode.icon(),
            attempts = attempts.mapToColor(),
            doneText = attempts.count { it != null }.toString().toTextSpec(),
            totalText = "/${attempts.count()}".toTextSpec(),
            currentAttemptIndex = attempts.indexOfLast { it != null },
        )
    }
}

/** Shows the daily objective after a result that moved it forward, the one completing it included. */
internal fun TopBannerManager.showObjectiveProgress(
    trainingMode: TrainingMode,
    before: List<Attempt.Result?>,
    after: List<Attempt.Result?>,
) {
    val progressed = before.any { it == null } && after.count { it != null } > before.count { it != null }
    if (progressed) show(ObjectiveProgressTopBannerState(attempts = after, trainingMode = trainingMode))
}
