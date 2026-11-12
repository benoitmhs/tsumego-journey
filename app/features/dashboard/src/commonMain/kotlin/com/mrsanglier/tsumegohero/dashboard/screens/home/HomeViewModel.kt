package com.mrsanglier.tsumegohero.dashboard.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mrsanglier.tsumegohero.app.coreui.resources.home_review_button
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_trophy
import com.mrsanglier.tsumegohero.app.coreui.resources.ranking_title
import com.mrsanglier.tsumegohero.coreui.extension.model.icon
import com.mrsanglier.tsumegohero.coreui.extension.model.label
import com.mrsanglier.tsumegohero.coreui.extension.toIconSpec
import com.mrsanglier.tsumegohero.coreui.resources.THDrawable
import com.mrsanglier.tsumegohero.coreui.theme.THTheme
import com.mrsanglier.tsumegohero.game.usecase.ObserveRankingStatusUseCase
import com.mrsanglier.tsumegohero.coreui.componants.button.ButtonStyle
import com.mrsanglier.tsumegohero.coreui.componants.button.THButtonState
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.dashboard.screens.home.composable.DailyObjectiveCardState
import com.mrsanglier.tsumegohero.dashboardgame.usecase.ObserveDailyObjectiveUseCase
import com.mrsanglier.tsumegohero.dashboardgame.usecase.ObserveDailyStreakUseCase
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.training.usecase.ObserveTrainingOverviewUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    observeDailyStreakUseCase: ObserveDailyStreakUseCase,
    observeDailyObjectiveUseCase: ObserveDailyObjectiveUseCase,
    observeTrainingOverviewUseCase: ObserveTrainingOverviewUseCase,
    observeRankingStatusUseCase: ObserveRankingStatusUseCase,
) : ViewModel() {

    internal val uiState: StateFlow<HomeViewModelState> = combine(
        observeDailyStreakUseCase(),
        observeDailyObjectiveUseCase(),
        observeTrainingOverviewUseCase(),
        observeRankingStatusUseCase(),
    ) { dailyStreak, dailyObjectives, overview, ranking ->
        HomeViewModelState(
            dailyStreakData = dailyStreak.data?.toCellData() ?: PlaceHolder.DailyStreak,
            dailyObjectiveCards = listOf(
                TrainingMode.Flash to dailyObjectives.flashProblemResults,
                TrainingMode.Classical to dailyObjectives.classicalProblemResults,
                TrainingMode.Difficult to dailyObjectives.difficultProblemResults,
            ).map { (mode, results) ->
                DailyObjectiveCardState(
                    attempts = results.map { it?.result },
                    title = mode.label(),
                    icon = mode.icon(),
                    status = overview.status(mode),
                    onClick = { startTraining(mode) },
                )
            } + DailyObjectiveCardState(
                attempts = dailyObjectives.rankingProblemResults.map { it?.result },
                title = THString.ranking_title.toTextSpec(),
                icon = THDrawable.ic_trophy.toIconSpec { THTheme.colors.content },
                status = ranking.status(),
                onClick = { navEvent.value = NavEvent.Ranking },
            ),
            reviewAction = overview.dueReviewCount.takeIf { it > 0 }?.let { count ->
                THButtonState(
                    text = THString.home_review_button.toTextSpec(count),
                    onClick = { startTraining(TrainingMode.Flash) },
                    style = ButtonStyle.Primary,
                )
            },
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        HomeViewModelState(),
    )

    internal val navEvent = MutableStateFlow<NavEvent?>(null)

    /** The study screen picks the problems from the mode pile. */
    private fun startTraining(trainingMode: TrainingMode) {
        navEvent.value = NavEvent.Training(trainingMode)
    }

    internal fun consumeNavigation() {
        navEvent.value = null
    }

    internal sealed interface NavEvent {
        data class Training(val trainingMode: TrainingMode) : NavEvent
        data object Ranking : NavEvent
    }
}
