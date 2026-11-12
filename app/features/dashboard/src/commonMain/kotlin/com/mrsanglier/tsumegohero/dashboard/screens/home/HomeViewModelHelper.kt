package com.mrsanglier.tsumegohero.dashboard.screens.home

import com.mrsanglier.tsumegohero.app.coreui.resources.fire_blue
import com.mrsanglier.tsumegohero.app.coreui.resources.fire_grey
import com.mrsanglier.tsumegohero.app.coreui.resources.fire_orange
import com.mrsanglier.tsumegohero.app.coreui.resources.home_status_none
import com.mrsanglier.tsumegohero.app.coreui.resources.home_status_ranking
import com.mrsanglier.tsumegohero.app.coreui.resources.home_status_ranking_unranked
import com.mrsanglier.tsumegohero.app.coreui.resources.home_status_reflex_learning
import com.mrsanglier.tsumegohero.app.coreui.resources.home_status_reflex_none
import com.mrsanglier.tsumegohero.coreui.componants.text.TextSpec
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.resources.THDrawable
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.dashboard.screens.home.composable.DailyStreakCellData
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.user.DailyStreak
import com.mrsanglier.tsumegohero.domain.training.model.StudiedCollection
import com.mrsanglier.tsumegohero.domain.training.model.TrainingOverview
import com.mrsanglier.tsumegohero.game.model.RankingStatus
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

/** Where the study mode stands: its current collection, if any. */
internal fun TrainingOverview.status(mode: TrainingMode): TextSpec {
    val collection = currentCollections[mode]
    return when {
        collection == null && mode == TrainingMode.Flash -> THString.home_status_reflex_none.toTextSpec()
        collection == null -> THString.home_status_none.toTextSpec()
        mode == TrainingMode.Flash -> THString.home_status_reflex_learning.toTextSpec(collection.label())
        else -> collection.label().toTextSpec()
    }
}

/** Rank and progress toward the next promotion. */
internal fun RankingStatus.status(): TextSpec =
    rank?.let { THString.home_status_ranking.toTextSpec(it.rawValue.lowercase(), successCount, windowSize) }
        ?: THString.home_status_ranking_unranked.toTextSpec()

private fun StudiedCollection.label(): String = "$name · ${(study.progress * 100).roundToInt()} %"

internal object PlaceHolder {
    val DailyStreak: DailyStreakCellData
        get() = DailyStreakCellData(imageRes = THDrawable.fire_grey, text = "-".toTextSpec(), alpha = 0.5f)
}
