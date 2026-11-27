package com.mrsanglier.tsumegohero.game.reflex

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_award_star
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_book_open
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_done_all
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_hourglass_half
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_refresh
import com.mrsanglier.tsumegohero.app.coreui.resources.reflex_button_known
import com.mrsanglier.tsumegohero.app.coreui.resources.reflex_button_retry
import com.mrsanglier.tsumegohero.app.coreui.resources.reflex_end_allLearned
import com.mrsanglier.tsumegohero.app.coreui.resources.study_noCollection_choose
import com.mrsanglier.tsumegohero.app.coreui.resources.study_noCollection_generate
import com.mrsanglier.tsumegohero.app.coreui.resources.study_noCollection_message
import com.mrsanglier.tsumegohero.app.coreui.resources.study_noCollection_title
import com.mrsanglier.tsumegohero.game.study.StudyCollectionSetupDelegate
import com.mrsanglier.tsumegohero.game.study.StudyCollectionSetupDelegateImpl
import com.mrsanglier.tsumegohero.app.coreui.resources.reflex_end_finish
import com.mrsanglier.tsumegohero.app.coreui.resources.reflex_end_learn
import com.mrsanglier.tsumegohero.app.coreui.resources.reflex_end_nextReview
import com.mrsanglier.tsumegohero.app.coreui.resources.reflex_end_nothingToReview_title
import com.mrsanglier.tsumegohero.app.coreui.resources.reflex_end_reviewDone_message
import com.mrsanglier.tsumegohero.app.coreui.resources.reflex_end_reviewDone_title
import com.mrsanglier.tsumegohero.app.coreui.resources.training_end_back
import com.mrsanglier.tsumegohero.app.coreui.resources.training_end_congrats_message
import com.mrsanglier.tsumegohero.app.coreui.resources.training_end_congrats_title
import com.mrsanglier.tsumegohero.app.coreui.resources.training_end_continue
import com.mrsanglier.tsumegohero.app.coreui.resources.reflex_title_learning
import com.mrsanglier.tsumegohero.app.coreui.resources.reflex_title_review
import com.mrsanglier.tsumegohero.core.extension.handleResult
import com.mrsanglier.tsumegohero.core.result.THResult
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
import com.mrsanglier.tsumegohero.coreui.resources.THPlurals
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.GameContext
import com.mrsanglier.tsumegohero.data.model.game.RawTsumego
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.game.TrainingPhase
import com.mrsanglier.tsumegohero.data.model.game.TsumegoSource
import com.mrsanglier.tsumegohero.data.model.training.DueReview
import com.mrsanglier.tsumegohero.domain.training.model.NextStudyProblem
import com.mrsanglier.tsumegohero.domain.training.usecase.CreateSrsCardUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.GetDaysToNextReviewUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.GetDueReviewsUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.GetNextStudyProblemUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.IsCollectionStudiedUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.IsReviewPileLowUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.MarkProblemKnownUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.ReviewSrsCardUseCase
import com.mrsanglier.tsumegohero.game.end.TrainingEndState
import com.mrsanglier.tsumegohero.game.game.delegate.BoardViewModelDelegate
import com.mrsanglier.tsumegohero.game.game.delegate.GameViewModelDelegate
import com.mrsanglier.tsumegohero.game.game.delegate.GameViewModelDelegateImpl
import com.mrsanglier.tsumegohero.game.game.delegate.defaultNextButton
import com.mrsanglier.tsumegohero.game.game.delegate.defaultRestartButton
import com.mrsanglier.tsumegohero.game.game.delegate.defaultReviewButton
import com.mrsanglier.tsumegohero.game.game.delegate.defaultSubmitButton
import com.mrsanglier.tsumegohero.game.game.section.GameActionState
import com.mrsanglier.tsumegohero.game.model.BoardConfig
import com.mrsanglier.tsumegohero.game.model.Game
import com.mrsanglier.tsumegohero.game.model.GameOption
import com.mrsanglier.tsumegohero.game.model.SgfNodeOutcome
import com.mrsanglier.tsumegohero.game.training.composable.showObjectiveProgress
import com.mrsanglier.tsumegohero.game.training.composable.DailyStreakTopBannerState
import com.mrsanglier.tsumegohero.game.usecase.ObserveCurrentDailyObjectiveUseCase
import com.mrsanglier.tsumegohero.game.usecase.SendGameResultUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Reflex session: the review pile of the day first, then the study of new problems.
 *
 * Review (ghost + autoplay): each due card is played once and rescheduled; the learning progress shows under the
 * board. A skip brings the card back tomorrow.
 *
 * Study (ghost, manual submission): each never studied problem is solved once to join the review pile.
 * - first attempt: no review before the result, "Already known" skips the problem for good
 * - failure: review and retry; the problem has to be solved to go on, without review after a retry
 * - the first attempt sets the first review interval, it is the only one recorded
 */
@Suppress("TooManyFunctions", "LargeClass")
class ReflexViewModel(
    private val gameDelegate: GameViewModelDelegateImpl,
    private val observeCurrentDailyObjectiveUseCase: ObserveCurrentDailyObjectiveUseCase,
    private val getDueReviewsUseCase: GetDueReviewsUseCase,
    private val reviewSrsCardUseCase: ReviewSrsCardUseCase,
    private val isReviewPileLowUseCase: IsReviewPileLowUseCase,
    private val getDaysToNextReviewUseCase: GetDaysToNextReviewUseCase,
    private val getNextStudyProblemUseCase: GetNextStudyProblemUseCase,
    private val isCollectionStudiedUseCase: IsCollectionStudiedUseCase,
    private val createSrsCardUseCase: CreateSrsCardUseCase,
    private val markProblemKnownUseCase: MarkProblemKnownUseCase,
    private val sendGameResultUseCase: SendGameResultUseCase,
    private val snackbarManager: SnackbarManager,
    private val topBannerManager: TopBannerManager,
    private val studyCollectionSetupDelegateImpl: StudyCollectionSetupDelegateImpl,
    savedStateHandle: SavedStateHandle,
) : GameViewModelDelegate by gameDelegate,
    BoardViewModelDelegate by gameDelegate,
    StudyCollectionSetupDelegate by studyCollectionSetupDelegateImpl,
    ViewModel() {

    private val args: ReflexDestination = savedStateHandle.toRoute()

    private val session = MutableStateFlow(Session())

    /** Rest of today's review pile, computed once at the start: it does not move while playing */
    private val reviewQueue = ArrayDeque<DueReview>()
    private var reviewedCount = 0

    /** First attempt of the studied problem: it sets the first review interval */
    private var firstAttempt: Pair<Attempt.Result, Long>? = null

    private val _navEvent = MutableStateFlow<ReflexNavEvent?>(null)
    internal val navEvent: StateFlow<ReflexNavEvent?> = _navEvent.asStateFlow()


    internal val uiState: StateFlow<ReflexViewModelState> = combine(
        gameFlow,
        session,
    ) { game, session ->
        ReflexViewModelState(
            title = session.title(),
            subtitle = (session.review?.collectionName ?: session.problem?.collectionName)?.toTextSpec(),
            boardState = game?.mapBoardUiState() ?: initialBoardUiState(),
            gameActionState = when {
                game == null -> initialGameActionState()
                session.review != null -> game.mapGameActionState(
                    onClickReview = ::openReview,
                    onClickNext = ::nextReview,
                    onSkipClick = ::passReview,
                )

                else -> game.studyActions(isFirstAttempt = session.attemptIndex == 0)
            },
            learningProgress = session.learningProgress,
            end = session.end?.toState(),
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ReflexViewModelState(
            title = TrainingMode.Flash.label(),
            subtitle = null,
            boardState = initialBoardUiState(),
            gameActionState = initialGameActionState(),
        ),
    )

    init {
        viewModelScope.launch { start() }
        viewModelScope.launch { initObserveGame(::onResult) }
    }

    // region Start

    private suspend fun start() {
        getDueReviewsUseCase(args.collectionId).handleResult(
            onSuccess = { dueReviews ->
                reviewQueue.addAll(dueReviews)
                if (reviewQueue.isEmpty()) startStudyOrNothingToReview() else playNextReview()
            },
            onError = snackbarManager::showError,
        )
    }

    /** Nothing to review: study, unless the collection studied alone has nothing left to study either. */
    private suspend fun startStudyOrNothingToReview() {
        val collectionId = args.collectionId
        if (collectionId != null && isCollectionStudied(collectionId)) {
            getDaysToNextReviewUseCase(collectionId).handleResult(
                onSuccess = { days -> session.update { it.copy(end = ReflexEnd.NothingToReview(days)) } },
                onError = snackbarManager::showError,
            )
        } else {
            loadNextProblem()
        }
    }

    // endregion

    // region Review

    private suspend fun playNextReview() {
        val review = reviewQueue.removeFirstOrNull() ?: return endReviews()
        session.value = Session(review = review)
        startTsumego(
            tsumegoId = review.userTsumegoId,
            gameOption = ReviewOption,
            source = TsumegoSource.UserCollection,
            // Reviews vary orientation and colors so the shape is recognized, not the picture. Learning keeps it as entered.
            boardConfig = BoardConfig.random(),
        )
    }

    private fun nextReview() {
        viewModelScope.launch { playNextReview() }
    }

    /** Skipped: the card comes back tomorrow. */
    private fun passReview() {
        val game = gameFlow.value ?: return
        viewModelScope.launch {
            onReviewResult(game.sgf, Attempt.Result.Skip)
            playNextReview()
        }
    }

    private suspend fun onReviewResult(rawTsumego: RawTsumego, result: Attempt.Result) {
        val review = session.value.review ?: return
        val resolutionTimeMs = getElapsedTime()
        sendResult(rawTsumego, result, resolutionTimeMs, TrainingPhase.Review)
        reviewedCount++

        reviewSrsCardUseCase(review.userTsumegoId, result, resolutionTimeMs).handleResult(
            onSuccess = { srsReview ->
                session.update {
                    it.copy(
                        learningProgress = LearningProgressState(
                            previous = srsReview.previousAssimilation,
                            current = srsReview.assimilation,
                            isLearned = srsReview.isLearned,
                            isLeech = srsReview.isLeech,
                        ),
                    )
                }
            },
            onError = snackbarManager::showError,
        )
    }

    /** End of the review pile: learning new problems comes first when the pile is low. */
    private suspend fun endReviews() {
        val collectionId = args.collectionId
        val canStudy = collectionId == null || !isCollectionStudied(collectionId)
        val isPileLow = (isReviewPileLowUseCase() as? THResult.Success)?.successData == true
        session.value = Session(
            end = ReflexEnd.ReviewsDone(reviewedCount = reviewedCount, canStudy = canStudy, studyFirst = isPileLow),
        )
    }

    // endregion

    // region Study

    /** Ghost mode without autoplay: the player plays both colors and submits the sequence. */
    private fun Game.studyActions(isFirstAttempt: Boolean): GameActionState {
        val review = defaultReviewButton(::openReview).takeIf { isFirstAttempt }
        return when {
            !isSequenceSubmitted -> GameActionState(
                validateButton = defaultSubmitButton(gameDelegate::submitSequence)
                    .copy(enabled = lastMove != null && !isSubmissionIncomplete),
                skipButton = THButtonState(
                    text = THString.reflex_button_known.toTextSpec(),
                    onClick = ::markKnown,
                    style = ButtonStyle.Secondary,
                ).takeIf { isFirstAttempt },
                actionButton = defaultRestartButton(gameDelegate::reset).takeIf { lastMove != null },
            )

            outcome == SgfNodeOutcome.SUCCESS -> GameActionState(
                validateButton = defaultNextButton(::nextProblem),
                skipButton = null,
                actionButton = review,
            )

            else -> GameActionState(
                validateButton = THButtonState(
                    text = THString.reflex_button_retry.toTextSpec(),
                    icon = THDrawable.ic_refresh.toIconSpec(),
                    onClick = ::retry,
                    style = ButtonStyle.Primary,
                ),
                skipButton = null,
                actionButton = review,
            )
        }
    }

    private suspend fun onStudyResult(rawTsumego: RawTsumego, result: Attempt.Result) {
        val current = session.value
        val problem = current.problem ?: return
        val resolutionTimeMs = getElapsedTime()

        if (current.attemptIndex == 0) {
            firstAttempt = result to resolutionTimeMs
            sendResult(rawTsumego, result, resolutionTimeMs, TrainingPhase.Learning)
        }

        // Solved: the problem joins the review pile, from its first attempt
        val (firstResult, firstTimeMs) = firstAttempt ?: return
        if (result == Attempt.Result.Success) {
            createSrsCardUseCase(problem.tsumegoId, firstResult, firstTimeMs).handleResult(
                onSuccess = {},
                onError = snackbarManager::showError,
            )
        }
    }

    private fun retry() {
        val problem = session.value.problem ?: return
        session.update { it.copy(attemptIndex = it.attemptIndex + 1) }
        viewModelScope.launch {
            startTsumego(tsumegoId = problem.tsumegoId, gameOption = StudyOption, source = TsumegoSource.UserCollection)
        }
    }

    private fun markKnown() {
        val problem = session.value.problem ?: return
        viewModelScope.launch {
            markProblemKnownUseCase(problem.tsumegoId).handleResult(
                onSuccess = { goOn(problem) },
                onError = snackbarManager::showError,
            )
        }
    }

    private fun nextProblem() {
        val problem = session.value.problem ?: return
        viewModelScope.launch { goOn(problem) }
    }

    /** Congratulates when [problem] was the last one of its collection, otherwise loads the next one. */
    private suspend fun goOn(problem: NextStudyProblem.Problem) {
        if (isCollectionStudied(problem.collectionId)) {
            session.value = Session(
                end = ReflexEnd.Congrats(problem.collectionName, canContinue = args.collectionId == null),
            )
        } else {
            loadNextProblem()
        }
    }

    private fun startStudy() {
        viewModelScope.launch { loadNextProblem() }
    }

    private suspend fun loadNextProblem() {
        getNextStudyProblemUseCase(args.collectionId).handleResult(
            onSuccess = { next ->
                when (next) {
                    is NextStudyProblem.Problem -> {
                        session.value = Session(problem = next)
                        firstAttempt = null
                        startTsumego(
                            tsumegoId = next.tsumegoId,
                            gameOption = StudyOption,
                            source = TsumegoSource.UserCollection,
                        )
                    }

                    is NextStudyProblem.CollectionFinished ->
                        session.value = Session(end = ReflexEnd.Congrats(next.collectionName, canContinue = false))

                    NextStudyProblem.NoCollection -> session.value = Session(end = ReflexEnd.NoCollection)
                }
            },
            onError = snackbarManager::showError,
        )
    }

    /** Collections without study mode: choosing one studies it in reflex. */
    private fun openCollectionChoice() {
        viewModelScope.chooseCollection(
            mode = TrainingMode.Flash,
            onReady = ::startStudy,
            onSeeCollections = { _navEvent.value = ReflexNavEvent.Back },
        )
    }

    private fun openGenerator() {
        viewModelScope.generateCollection(mode = TrainingMode.Flash, onReady = ::startStudy)
    }

    // endregion

    private suspend fun onResult(rawTsumego: RawTsumego, result: Attempt.Result) {
        if (session.value.review != null) onReviewResult(rawTsumego, result) else onStudyResult(rawTsumego, result)
    }

    private suspend fun sendResult(
        rawTsumego: RawTsumego,
        result: Attempt.Result,
        resolutionTimeMs: Long,
        phase: TrainingPhase,
    ) {
        val objectiveBefore = observeCurrentDailyObjectiveUseCase(TrainingMode.Flash).first()
        sendGameResultUseCase(
            result = result,
            tsumego = rawTsumego,
            gameContext = GameContext.Training(TrainingMode.Flash, phase),
            resolutionTimeMs = resolutionTimeMs,
            source = TsumegoSource.UserCollection,
        ).handleResult(
            onSuccess = { data ->
                topBannerManager.showObjectiveProgress(
                    trainingMode = TrainingMode.Flash,
                    before = objectiveBefore,
                    after = observeCurrentDailyObjectiveUseCase(TrainingMode.Flash).first(),
                )
                data.dailyStreakNotif?.let { topBannerManager.show(DailyStreakTopBannerState(it)) }
            },
            onError = snackbarManager::showError,
        )
    }

    private suspend fun isCollectionStudied(collectionId: String): Boolean =
        (isCollectionStudiedUseCase(collectionId) as? THResult.Success)?.successData == true

    private fun openReview() {
        val tsumegoId = session.value.let { it.review?.userTsumegoId ?: it.problem?.tsumegoId } ?: return
        _navEvent.value = ReflexNavEvent.Review(tsumegoId, gameFlow.value?.boardConfig ?: BoardConfig.None)
    }

    private fun back() {
        _navEvent.value = ReflexNavEvent.Back
    }

    private fun ReflexEnd.toState(): TrainingEndState = when (this) {
        is ReflexEnd.ReviewsDone -> TrainingEndState(
            icon = THDrawable.ic_done_all.toIconSpec(),
            title = THString.reflex_end_reviewDone_title.toTextSpec(),
            message = THPlurals.reflex_end_reviewDone_message.toTextSpec(reviewedCount, reviewedCount),
            buttons = reviewsDoneButtons(),
        )

        is ReflexEnd.NothingToReview -> TrainingEndState(
            icon = THDrawable.ic_hourglass_half.toIconSpec(),
            title = THString.reflex_end_nothingToReview_title.toTextSpec(),
            message = daysToNextReview?.let { THPlurals.reflex_end_nextReview.toTextSpec(it, it) }
                ?: THString.reflex_end_allLearned.toTextSpec(),
            buttons = listOf(button(THString.training_end_back.toTextSpec(), ButtonStyle.Primary, ::back)),
        )

        is ReflexEnd.Congrats -> TrainingEndState(
            icon = THDrawable.ic_award_star.toIconSpec(),
            title = THString.training_end_congrats_title.toTextSpec(),
            message = THString.training_end_congrats_message.toTextSpec(collectionName),
            buttons = if (canContinue) {
                listOf(
                    button(THString.training_end_continue.toTextSpec(), ButtonStyle.Primary, ::startStudy),
                    button(THString.training_end_back.toTextSpec(), ButtonStyle.Text, ::back),
                )
            } else {
                listOf(button(THString.training_end_back.toTextSpec(), ButtonStyle.Primary, ::back))
            },
        )

        ReflexEnd.NoCollection -> TrainingEndState(
            icon = THDrawable.ic_book_open.toIconSpec(),
            title = THString.study_noCollection_title.toTextSpec(),
            message = THString.study_noCollection_message.toTextSpec(TrainingMode.Flash.label()),
            buttons = listOf(
                button(THString.study_noCollection_choose.toTextSpec(), ButtonStyle.Primary, ::openCollectionChoice),
                button(THString.study_noCollection_generate.toTextSpec(), ButtonStyle.Secondary, ::openGenerator),
                button(THString.training_end_back.toTextSpec(), ButtonStyle.Text, ::back),
            ),
        )
    }

    /** Learning comes first when the review pile is low, finishing otherwise. */
    private fun ReflexEnd.ReviewsDone.reviewsDoneButtons(): List<THButtonState> {
        if (!canStudy) return listOf(button(THString.training_end_back.toTextSpec(), ButtonStyle.Primary, ::back))
        val learn = THString.reflex_end_learn.toTextSpec()
        val finish = THString.reflex_end_finish.toTextSpec()
        return if (studyFirst) {
            listOf(button(learn, ButtonStyle.Primary, ::startStudy), button(finish, ButtonStyle.Text, ::back))
        } else {
            listOf(button(finish, ButtonStyle.Primary, ::back), button(learn, ButtonStyle.Text, ::startStudy))
        }
    }

    private fun button(text: TextSpec, style: ButtonStyle, onClick: () -> Unit): THButtonState =
        THButtonState(text = text, onClick = onClick, style = style)

    internal fun consumeNavigation() {
        _navEvent.value = null
    }

    /**
     * @property review card being reviewed (review phase)
     * @property problem problem being studied (study phase)
     * @property attemptIndex 0 for the first attempt of the studied problem, then one per retry
     * @property learningProgress shown under the board after a review result
     */
    private data class Session(
        val review: DueReview? = null,
        val problem: NextStudyProblem.Problem? = null,
        val attemptIndex: Int = 0,
        val learningProgress: LearningProgressState? = null,
        val end: ReflexEnd? = null,
    )

    /** Reflex, with the phase being played: review or learning. */
    private fun Session.title(): TextSpec = when {
        review != null -> THString.reflex_title_review.toTextSpec()
        problem != null -> THString.reflex_title_learning.toTextSpec()
        else -> TrainingMode.Flash.label()
    }

    private sealed interface ReflexEnd {
        /** @property studyFirst the review pile is low: learning new problems is put forward */
        data class ReviewsDone(val reviewedCount: Int, val canStudy: Boolean, val studyFirst: Boolean) : ReflexEnd

        /** The collection reviewed alone has nothing to review today nor to study. */
        data class NothingToReview(val daysToNextReview: Int?) : ReflexEnd
        data class Congrats(val collectionName: String, val canContinue: Boolean) : ReflexEnd
        data object NoCollection : ReflexEnd
    }

    private companion object {
        val ReviewOption = GameOption(autoPlay = true, ghost = true)
        val StudyOption = GameOption(autoPlay = false, ghost = true)
    }
}

internal sealed interface ReflexNavEvent {
    data class Review(val tsumegoId: String, val boardConfig: BoardConfig) : ReflexNavEvent
    data object Back : ReflexNavEvent
}
