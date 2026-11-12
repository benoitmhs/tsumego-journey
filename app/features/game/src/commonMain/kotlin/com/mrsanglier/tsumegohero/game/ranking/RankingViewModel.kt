package com.mrsanglier.tsumegohero.game.ranking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_school
import com.mrsanglier.tsumegohero.app.coreui.resources.ranking_rank_continue
import com.mrsanglier.tsumegohero.app.coreui.resources.ranking_rank_message
import com.mrsanglier.tsumegohero.app.coreui.resources.ranking_rank_start
import com.mrsanglier.tsumegohero.app.coreui.resources.ranking_rank_title
import com.mrsanglier.tsumegohero.app.coreui.resources.ranking_subtitle
import com.mrsanglier.tsumegohero.app.coreui.resources.ranking_title
import com.mrsanglier.tsumegohero.app.coreui.resources.training_end_back
import com.mrsanglier.tsumegohero.core.extension.handleResult
import com.mrsanglier.tsumegohero.coreui.componants.button.ButtonStyle
import com.mrsanglier.tsumegohero.coreui.componants.button.THButtonState
import com.mrsanglier.tsumegohero.coreui.componants.modalbottomsheet.THModalBottomSheetState
import com.mrsanglier.tsumegohero.coreui.componants.snackbar.SnackbarManager
import com.mrsanglier.tsumegohero.coreui.componants.snackbar.showError
import com.mrsanglier.tsumegohero.coreui.componants.topbanner.TopBannerManager
import com.mrsanglier.tsumegohero.coreui.extension.toIconSpec
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.resources.THDrawable
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.GameContext
import com.mrsanglier.tsumegohero.data.model.game.Rank
import com.mrsanglier.tsumegohero.data.model.game.RawTsumego
import com.mrsanglier.tsumegohero.data.model.game.TsumegoSource
import com.mrsanglier.tsumegohero.game.end.TrainingEndState
import com.mrsanglier.tsumegohero.game.game.delegate.BoardViewModelDelegate
import com.mrsanglier.tsumegohero.game.game.delegate.GameViewModelDelegate
import com.mrsanglier.tsumegohero.game.game.delegate.GameViewModelDelegateImpl
import com.mrsanglier.tsumegohero.game.model.BoardConfig
import com.mrsanglier.tsumegohero.game.model.GameOption
import com.mrsanglier.tsumegohero.game.model.NextRankingProblem
import com.mrsanglier.tsumegohero.game.rankestimation.composable.DeclareRankBottomSheet
import com.mrsanglier.tsumegohero.game.training.TrainingViewModelState
import com.mrsanglier.tsumegohero.game.training.composable.CurrentDailyObjectiveProgressState
import com.mrsanglier.tsumegohero.game.training.composable.DailyStreakTopBannerState
import com.mrsanglier.tsumegohero.game.usecase.GetNextRankingProblemUseCase
import com.mrsanglier.tsumegohero.game.usecase.ObserveCurrentDailyObjectiveUseCase
import com.mrsanglier.tsumegohero.game.usecase.SendGameResultUseCase
import com.mrsanglier.tsumegohero.rankestimation.usecase.GetNextRankEstimationTsumegoUseCase
import com.mrsanglier.tsumegohero.rankestimation.usecase.ObserveRankEstimationInProgressUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Ranking on the bundled database at the user rank: the only flow that moves the level. */
class RankingViewModel(
    gameViewModelDelegateImpl: GameViewModelDelegateImpl,
    observeCurrentDailyObjectiveUseCase: ObserveCurrentDailyObjectiveUseCase,
    private val snackbarManager: SnackbarManager,
    private val sendGameResultUseCase: SendGameResultUseCase,
    private val getNextRankingProblemUseCase: GetNextRankingProblemUseCase,
    private val topBannerManager: TopBannerManager,
    private val observeRankEstimationInProgressUseCase: ObserveRankEstimationInProgressUseCase,
    private val getNextRankEstimationTsumegoUseCase: GetNextRankEstimationTsumegoUseCase,
) : GameViewModelDelegate by gameViewModelDelegateImpl,
    BoardViewModelDelegate by gameViewModelDelegateImpl,
    ViewModel() {

    private val title = THString.ranking_title.toTextSpec()

    private val currentRank = MutableStateFlow<Rank?>(null)

    /** Not null when the rank is not estimated: true when a test is already started. */
    private val rankRequired = MutableStateFlow<Boolean?>(null)

    internal val uiState: StateFlow<TrainingViewModelState> = combine(
        gameFlow,
        observeCurrentDailyObjectiveUseCase.ranking(),
        currentRank,
        rankRequired,
    ) { game, objectiveAttempts, rank, rankRequired ->
        TrainingViewModelState(
            title = title,
            subtitle = rank?.let { THString.ranking_subtitle.toTextSpec(it.rawValue.lowercase()) },
            boardState = game?.mapBoardUiState() ?: initialBoardUiState(),
            gameActionState = game?.mapGameActionState(
                onClickReview = { _navEvent.value = RankingNavEvent.Review(game.sgf.id, game.boardConfig) },
                onClickNext = ::next,
                onSkipClick = ::skip,
            ) ?: initialGameActionState(),
            currentDailyObectiveProgress = CurrentDailyObjectiveProgressState(objectiveAttempts),
            end = rankRequired?.let(::rankRequiredState),
        )
    }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            initialState(),
        )

    private val _navEvent = MutableStateFlow<RankingNavEvent?>(null)
    internal val navEvent: StateFlow<RankingNavEvent?> = _navEvent.asStateFlow()

    private val _bottomSheet = MutableStateFlow<THModalBottomSheetState?>(null)
    internal val bottomSheet: StateFlow<THModalBottomSheetState?> = _bottomSheet.asStateFlow()

    init {
        viewModelScope.launch { loadNextProblem() }

        viewModelScope.launch {
            initObserveGame { rawTsumego, result ->
                submitResult(rawTsumego, result)
            }
        }
    }

    private fun initialState(): TrainingViewModelState = TrainingViewModelState(
        title = title,
        subtitle = null,
        gameActionState = initialGameActionState(),
        boardState = initialBoardUiState(),
        currentDailyObectiveProgress = CurrentDailyObjectiveProgressState(emptyList()),
    )

    private suspend fun submitResult(rawTsumego: RawTsumego, result: Attempt.Result) {
        sendGameResultUseCase(
            result = result,
            tsumego = rawTsumego,
            gameContext = GameContext.Ranking,
            resolutionTimeMs = getElapsedTime(),
            source = TsumegoSource.Library,
        ).handleResult(
            onSuccess = { data ->
                data.promotion?.let { promotedRank ->
                    _navEvent.value = RankingNavEvent.Promotion(promotedRank)
                }
                data.dailyStreakNotif?.let { streakCount ->
                    topBannerManager.show(DailyStreakTopBannerState(streakCount))
                }
            },
            onError = snackbarManager::showError,
        )
    }

    /** A skipped problem counts as a failure. */
    private fun skip() {
        val game = gameFlow.value ?: return
        viewModelScope.launch {
            submitResult(game.sgf, Attempt.Result.Skip)
            loadNextProblem()
        }
    }

    private fun next() {
        viewModelScope.launch { loadNextProblem() }
    }

    private suspend fun loadNextProblem() {
        getNextRankingProblemUseCase().handleResult(
            onSuccess = { next ->
                when (next) {
                    is NextRankingProblem.Problem -> {
                        rankRequired.value = null
                        currentRank.value = next.rank
                        startTsumego(tsumegoId = next.tsumegoId, gameOption = RankingOption, source = TsumegoSource.Library)
                    }

                    NextRankingProblem.RankRequired ->
                        rankRequired.value = observeRankEstimationInProgressUseCase().first()
                }
            },
            onError = snackbarManager::showError,
        )
    }

    private fun openDeclareRank() {
        _bottomSheet.value = DeclareRankBottomSheet(
            onRankSelected = ::startRankEstimation,
            onDismiss = { _bottomSheet.value = null },
        )
    }

    /** @param declaredRank the rank declared to start the test, null to continue it */
    private fun startRankEstimation(declaredRank: Rank?) {
        _bottomSheet.value = null
        viewModelScope.launch {
            getNextRankEstimationTsumegoUseCase(declaredRank).handleResult(
                onSuccess = { tsumegoId ->
                    if (tsumegoId != null) _navEvent.value = RankingNavEvent.RankEstimation(tsumegoId)
                },
                onError = snackbarManager::showError,
            )
        }
    }

    private fun rankRequiredState(estimationInProgress: Boolean): TrainingEndState = TrainingEndState(
        icon = THDrawable.ic_school.toIconSpec(),
        title = THString.ranking_rank_title.toTextSpec(),
        message = THString.ranking_rank_message.toTextSpec(),
        buttons = listOf(
            if (estimationInProgress) {
                THButtonState(
                    text = THString.ranking_rank_continue.toTextSpec(),
                    onClick = { startRankEstimation(declaredRank = null) },
                    style = ButtonStyle.Primary,
                )
            } else {
                THButtonState(
                    text = THString.ranking_rank_start.toTextSpec(),
                    onClick = ::openDeclareRank,
                    style = ButtonStyle.Primary,
                )
            },
            THButtonState(
                text = THString.training_end_back.toTextSpec(),
                onClick = { _navEvent.value = RankingNavEvent.Back },
                style = ButtonStyle.Text,
            ),
        ),
    )

    fun consumeNavigation() {
        _navEvent.value = null
    }

    private companion object {
        val RankingOption = GameOption(autoPlay = false, ghost = true)
    }
}

internal sealed interface RankingNavEvent {
    data class Review(val tsumegoId: String, val boardConfig: BoardConfig) : RankingNavEvent
    data class Promotion(val rank: Rank) : RankingNavEvent
    data class RankEstimation(val tsumegoId: String) : RankingNavEvent
    data object Back : RankingNavEvent
}
