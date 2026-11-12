package com.mrsanglier.tsumegohero.dashboard.screens.home

import androidx.compose.runtime.Immutable
import com.mrsanglier.tsumegohero.coreui.componants.button.THButtonState
import com.mrsanglier.tsumegohero.dashboard.screens.home.composable.DailyObjectiveCardState
import com.mrsanglier.tsumegohero.dashboard.screens.home.composable.DailyStreakCellData

/**
 * @property reviewAction shown while reflex reviews are due: the most urgent task of the day
 */
@Immutable
internal data class HomeViewModelState(
    val dailyStreakData: DailyStreakCellData = PlaceHolder.DailyStreak,
    val dailyObjectiveCards: List<DailyObjectiveCardState>? = null,
    val reviewAction: THButtonState? = null,
)
