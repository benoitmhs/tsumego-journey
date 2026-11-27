package com.mrsanglier.tsumegohero.game.training

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_award_star
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_book_open
import com.mrsanglier.tsumegohero.app.coreui.resources.study_noCollection_choose
import com.mrsanglier.tsumegohero.app.coreui.resources.study_noCollection_generate
import com.mrsanglier.tsumegohero.app.coreui.resources.study_noCollection_message
import com.mrsanglier.tsumegohero.app.coreui.resources.study_noCollection_title
import com.mrsanglier.tsumegohero.game.study.StudyCollectionSetupDelegate
import com.mrsanglier.tsumegohero.game.study.StudyCollectionSetupDelegateImpl
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_hourglass_half
import com.mrsanglier.tsumegohero.app.coreui.resources.training_end_back
import com.mrsanglier.tsumegohero.app.coreui.resources.training_end_congrats_message
import com.mrsanglier.tsumegohero.app.coreui.resources.training_end_congrats_title
import com.mrsanglier.tsumegohero.app.coreui.resources.training_end_continue
import com.mrsanglier.tsumegohero.app.coreui.resources.training_end_tomorrow_message
import com.mrsanglier.tsumegohero.app.coreui.resources.training_end_tomorrow_title
import com.mrsanglier.tsumegohero.core.extension.handleResult
import com.mrsanglier.tsumegohero.coreui.componants.button.ButtonStyle
import com.mrsanglier.tsumegohero.coreui.componants.button.THButtonState
import com.mrsanglier.tsumegohero.coreui.componants.snackbar.SnackbarManager
import com.mrsanglier.tsumegohero.coreui.componants.snackbar.showError
import com.mrsanglier.tsumegohero.coreui.componants.text.TextSpec
import com.mrsanglier.tsumegohero.coreui.componants.topbanner.TopBannerManager
import com.mrsanglier.tsumegohero.coreui.extension.model.label
import com.mrsanglier.tsumegohero.coreui.extension.toIconSpec
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.resources.THDrawable
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.GameContext
import com.mrsanglier.tsumegohero.data.model.game.RawTsumego
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.game.TrainingPhase
import com.mrsanglier.tsumegohero.data.model.game.TsumegoSource
import com.mrsanglier.tsumegohero.domain.training.model.NextTrainingProblem
import com.mrsanglier.tsumegohero.domain.training.usecase.GetNextTrainingProblemUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.RecordCollectionResultUseCase
import com.mrsanglier.tsumegohero.game.end.TrainingEndState
import com.mrsanglier.tsumegohero.game.game.delegate.BoardViewModelDelegate
import com.mrsanglier.tsumegohero.game.game.delegate.GameViewModelDelegate
import com.mrsanglier.tsumegohero.game.game.delegate.GameViewModelDelegateImpl
import com.mrsanglier.tsumegohero.game.model.BoardConfig
import com.mrsanglier.tsumegohero.game.model.GameOption
import com.mrsanglier.tsumegohero.game.training.composable.showObjectiveProgress
import com.mrsanglier.tsumegohero.game.training.composable.DailyStreakTopBannerState
import com.mrsanglier.tsumegohero.game.usecase.ObserveCurrentDailyObjectiveUseCase
import com.mrsanglier.tsumegohero.game.usecase.SendGameResultData
import com.mrsanglier.tsumegohero.game.usecase.SendGameResultUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Training session of a mode: on a single collection when launched from it, otherwise on the mode pile
 * (its collections first started first). The bundled database belongs to the ranking.
 */
class TrainingViewModel(
    gameViewModelDelegateImpl: GameViewModelDelegateImpl,
    private val observeCurrentDailyObjectiveUseCase: ObserveCurrentDailyObjectiveUseCase,
    private val snackbarManager: SnackbarManager,
    private val sendGameResultUseCase: SendGameResultUseCase,
    private val getNextTrainingProblemUseCase: GetNextTrainingProblemUseCase,
    private val recordCollectionResultUseCase: RecordCollectionResultUseCase,
    private val topBannerManager: TopBannerManager,
    private val studyCollectionSetupDelegateImpl: StudyCollectionSetupDelegateImpl,
    savedStateHandle: SavedStateHandle,
) : GameViewModelDelegate by gameViewModelDelegateImpl,
    BoardViewModelDelegate by gameViewModelDelegateImpl,
    StudyCollectionSetupDelegate by studyCollectionSetupDelegateImpl,
    ViewModel() {

    private val args: TrainingDestination = savedStateHandle.toRoute()
    private val mode: TrainingMode = args.trainingMode
    // Depth mode: the opponent answers automatically so the player only reads their own moves
    private val gameOption = GameOption(autoPlay = args.autoPlay || mode == TrainingMode.Difficult, ghost = args.ghost)
    private val title = mode.label()

    private val currentProblem = MutableStateFlow<NextTrainingProblem.UserProblem?>(null)
    private val end = MutableStateFlow<TrainingEnd?>(null)

    /** Name of the collection the last result finished: congratulated before the next problem */
    private var finishedCollectionName: String? = null

    internal val uiState: StateFlow<TrainingViewModelState> = combine(
        gameFlow,
        currentProblem,
        end,
    ) { game, problem, end ->
        TrainingViewModelState(
            title = title,
            subtitle = problem?.collectionName?.toTextSpec(),
            boardState = game?.mapBoardUiState() ?: initialBoardUiState(),
            gameActionState = game?.mapGameActionState(
                onClickReview = {
                    _navEvent.value = TrainingNavEvent.Review(game.sgf.id, game.boardConfig, TsumegoSource.UserCollection)
                },
                onClickNext = ::next,
                onSkipClick = ::skip,
            ) ?: initialGameActionState(),
            end = end?.toState(),
        )
    }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            initialState(),
        )

    private val _navEvent = MutableStateFlow<TrainingNavEvent?>(null)
    internal val navEvent: StateFlow<TrainingNavEvent?> = _navEvent.asStateFlow()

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
    )

    private suspend fun submitResult(rawTsumego: RawTsumego, result: Attempt.Result) {
        val problem = currentProblem.value ?: return
        val resolutionTimeMs = getElapsedTime()
        val objectiveBefore = observeCurrentDailyObjectiveUseCase(mode).first()

        sendGameResultUseCase(
            result = result,
            tsumego = rawTsumego,
            gameContext = GameContext.Training(mode, phase),
            resolutionTimeMs = resolutionTimeMs,
            source = TsumegoSource.UserCollection,
        ).handleResult(
            onSuccess = { data ->
                topBannerManager.showObjectiveProgress(
                    trainingMode = mode,
                    before = objectiveBefore,
                    after = observeCurrentDailyObjectiveUseCase(mode).first(),
                )
                showStreakBanner(data)
            },
            onError = snackbarManager::showError,
        )

        recordCollectionResultUseCase(
            mode = mode,
            collectionId = problem.collectionId,
            userTsumegoId = problem.tsumegoId,
            result = result,
            resolutionTimeMs = resolutionTimeMs,
        ).handleResult(
            onSuccess = { isFinished -> if (isFinished) finishedCollectionName = problem.collectionName },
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
        val finishedName = finishedCollectionName
        if (finishedName != null) {
            finishedCollectionName = null
            // From the mode pile, the next collection follows the congratulations
            end.value = TrainingEnd.Congrats(collectionName = finishedName, canContinue = args.collectionId == null)
            return
        }
        viewModelScope.launch { loadNextProblem() }
    }

    private fun continueTraining() {
        end.value = null
        viewModelScope.launch { loadNextProblem() }
    }

    private suspend fun loadNextProblem() {
        getNextTrainingProblemUseCase(mode = mode, collectionId = args.collectionId).handleResult(
            onSuccess = { next ->
                when (next) {
                    is NextTrainingProblem.UserProblem -> play(next)
                    is NextTrainingProblem.CollectionFinished ->
                        end.value = TrainingEnd.Congrats(collectionName = next.collectionName, canContinue = false)

                    is NextTrainingProblem.NothingToday -> end.value = TrainingEnd.Tomorrow(next.collectionName)
                    NextTrainingProblem.NoCollection -> end.value = TrainingEnd.NoCollection
                }
            },
            onError = snackbarManager::showError,
        )
    }

    private suspend fun play(problem: NextTrainingProblem.UserProblem) {
        end.value = null
        currentProblem.value = problem
        startTsumego(
            tsumegoId = problem.tsumegoId,
            gameOption = gameOption,
            source = TsumegoSource.UserCollection,
            // Precision is about recognizing the shape: vary orientation and colors. Depth keeps the board as entered.
            boardConfig = if (phase == TrainingPhase.Precision) BoardConfig.random() else BoardConfig.None,
        )
    }

    private fun chooseCollection() {
        viewModelScope.chooseCollection(
            mode = mode,
            onReady = ::continueTraining,
            onSeeCollections = { _navEvent.value = TrainingNavEvent.Back },
        )
    }

    private fun generateCollection() {
        viewModelScope.generateCollection(mode = mode, onReady = ::continueTraining)
    }

    private fun showStreakBanner(data: SendGameResultData) {
        data.dailyStreakNotif?.let { streakCount ->
            topBannerManager.show(DailyStreakTopBannerState(streakCount))
        }
    }

    private val phase: TrainingPhase
        get() = if (mode == TrainingMode.Difficult) TrainingPhase.Depth else TrainingPhase.Precision

    private fun TrainingEnd.toState(): TrainingEndState {
        val back = THButtonState(
            text = THString.training_end_back.toTextSpec(),
            onClick = { _navEvent.value = TrainingNavEvent.Back },
            style = ButtonStyle.Primary,
        )
        return when (this) {
            is TrainingEnd.Congrats -> TrainingEndState(
                icon = THDrawable.ic_award_star.toIconSpec(),
                title = THString.training_end_congrats_title.toTextSpec(),
                message = THString.training_end_congrats_message.toTextSpec(collectionName),
                buttons = if (canContinue) {
                    listOf(
                        THButtonState(
                            text = THString.training_end_continue.toTextSpec(),
                            onClick = ::continueTraining,
                            style = ButtonStyle.Primary,
                        ),
                        back.copy(style = ButtonStyle.Text),
                    )
                } else {
                    listOf(back)
                },
            )

            is TrainingEnd.Tomorrow -> TrainingEndState(
                icon = THDrawable.ic_hourglass_half.toIconSpec(),
                title = THString.training_end_tomorrow_title.toTextSpec(),
                message = THString.training_end_tomorrow_message.toTextSpec(collectionName),
                buttons = listOf(back),
            )

            TrainingEnd.NoCollection -> TrainingEndState(
                icon = THDrawable.ic_book_open.toIconSpec(),
                title = THString.study_noCollection_title.toTextSpec(),
                message = THString.study_noCollection_message.toTextSpec(mode.label()),
                buttons = listOf(
                    THButtonState(
                        text = THString.study_noCollection_choose.toTextSpec(),
                        onClick = ::chooseCollection,
                        style = ButtonStyle.Primary,
                    ),
                    THButtonState(
                        text = THString.study_noCollection_generate.toTextSpec(),
                        onClick = ::generateCollection,
                        style = ButtonStyle.Secondary,
                    ),
                    back.copy(style = ButtonStyle.Text),
                ),
            )
        }
    }

    fun consumeNavigation() {
        _navEvent.value = null
    }

    private sealed interface TrainingEnd {
        data class Congrats(val collectionName: String, val canContinue: Boolean) : TrainingEnd
        data class Tomorrow(val collectionName: String) : TrainingEnd
        data object NoCollection : TrainingEnd
    }
}

internal sealed interface TrainingNavEvent {
    data class Review(val tsumegoId: String, val boardConfig: BoardConfig, val source: TsumegoSource) : TrainingNavEvent
    data object Back : TrainingNavEvent
}
