package com.mrsanglier.tsumegohero.dashboard.screens.home

import com.mrsanglier.tsumegohero.app.coreui.resources.fire_blue
import com.mrsanglier.tsumegohero.app.coreui.resources.fire_grey
import com.mrsanglier.tsumegohero.app.coreui.resources.fire_orange
import com.mrsanglier.tsumegohero.app.coreui.resources.home_status_collection
import com.mrsanglier.tsumegohero.app.coreui.resources.home_status_none
import com.mrsanglier.tsumegohero.app.coreui.resources.home_status_reflex_due
import com.mrsanglier.tsumegohero.app.coreui.resources.home_status_reflex_learning
import com.mrsanglier.tsumegohero.app.coreui.resources.home_status_reflex_none
import com.mrsanglier.tsumegohero.coreui.extension.model.icon
import com.mrsanglier.tsumegohero.coreui.extension.model.label
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.resources.THDrawable
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.dashboard.screens.home.composable.DailyStreakCellData
import com.mrsanglier.tsumegohero.dashboard.screens.home.composable.TrainingCardState
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.user.DailyStreak
import com.mrsanglier.tsumegohero.domain.training.model.StudiedCollection
import com.mrsanglier.tsumegohero.domain.training.model.TrainingOverview
import kotlin.math.roundToInt

internal fun DailyStreak.toCellData(): DailyStreakCellData {
    val imageRes = when (status) {
        DailyStreak.Status.Today,
        DailyStreak.Status.Hot -> THDrawable.fire_orange

        DailyStreak.Status.Cold -> THDrawable.fire_blue
        DailyStreak.Status.Unactive -> THDrawable.fire_grey
    }

    val alpha = if (status == DailyStreak.Status.Today) 1f else 0.5f
    val text = if (streakCount > 0) streakCount.toString() else "-"

    return DailyStreakCellData(
        imageRes = imageRes,
        text = text.toTextSpec(),
        alpha = alpha,
    )
}

/** Card of a study mode: its current collection and the daily objective. */
internal fun TrainingOverview.toCardState(
    mode: TrainingMode,
    objectiveAttempts: List<Attempt.Result?>,
    onClick: () -> Unit,
): TrainingCardState {
    val collection = currentCollections[mode]
    val isReflex = mode == TrainingMode.Flash
    return TrainingCardState(
        title = mode.label(),
        icon = mode.icon(),
        collection = when {
            collection == null && isReflex -> THString.home_status_reflex_none.toTextSpec()
            collection == null -> THString.home_status_none.toTextSpec()
            isReflex -> THString.home_status_reflex_learning.toTextSpec(collection.label())
            else -> collection.label().toTextSpec()
        },
        details = collection?.study?.let {
            THString.home_status_collection.toTextSpec(it.masteredCount, it.problemCount, it.inProgressCount)
        },
        dueReviews = dueReviewCount.takeIf { isReflex && it > 0 }?.let {
            THString.home_status_reflex_due.toTextSpec(it)
        },
        objectiveAttempts = objectiveAttempts,
        onClick = onClick,
    )
}

private fun StudiedCollection.label(): String = "$name · ${(study.progress * 100).roundToInt()} %"

internal object PlaceHolder {
    val DailyStreak: DailyStreakCellData
        get() = DailyStreakCellData(imageRes = THDrawable.fire_grey, text = "-".toTextSpec(), alpha = 0.5f)
}
