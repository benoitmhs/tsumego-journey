package com.mrsanglier.tsumegohero.game.game.delegate

import com.mrsanglier.tsumegohero.core.error.THGameError
import com.mrsanglier.tsumegohero.core.extension.handleResult
import com.mrsanglier.tsumegohero.coreui.componants.snackbar.SnackbarManager
import com.mrsanglier.tsumegohero.coreui.componants.snackbar.showError
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.RawTsumego
import com.mrsanglier.tsumegohero.data.model.game.TsumegoSource
import com.mrsanglier.tsumegohero.game.game.section.GameActionState
import com.mrsanglier.tsumegohero.game.model.Cell
import com.mrsanglier.tsumegohero.game.model.BoardConfig
import com.mrsanglier.tsumegohero.game.model.Game
import com.mrsanglier.tsumegohero.game.model.GameOption
import com.mrsanglier.tsumegohero.game.model.SgfNodeOutcome
import com.mrsanglier.tsumegohero.game.usecase.PlayBothColorsMoveUseCase
import com.mrsanglier.tsumegohero.game.usecase.PlayFreeMoveUseCase
import com.mrsanglier.tsumegohero.game.usecase.PlayOpponentMoveUseCase
import com.mrsanglier.tsumegohero.game.usecase.PlayPlayerMoveUseCase
import com.mrsanglier.tsumegohero.game.usecase.RestartGameUseCase
import com.mrsanglier.tsumegohero.game.usecase.SubmitSequenceUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

internal val OPPONENT_TURN_DELAY: Duration = 500.milliseconds
internal val GHOST_STONE_FADE_DURATION: Duration = 1000.milliseconds

interface GameViewModelDelegate {
    fun Game.mapGameActionState(
        onClickReview: () -> Unit,
        onClickNext: () -> Unit,
        onSkipClick: () -> Unit,
    ): GameActionState

    fun initialGameActionState(): GameActionState

    fun onClickCell(cell: Cell)
    suspend fun startTsumego(
        tsumegoId: String,
        gameOption: GameOption,
        source: TsumegoSource = TsumegoSource.Library,
        boardConfig: BoardConfig? = null,
    )
    fun getElapsedTime(): Long
    suspend fun initObserveGame(submitResult: suspend (RawTsumego, Attempt.Result) -> Unit)

}

class GameViewModelDelegateImpl(
    boardDelegate: BoardViewModelDelegateImpl,
    private val playFreeMoveUseCase: PlayFreeMoveUseCase,
    private val playPlayerMoveUseCase: PlayPlayerMoveUseCase,
    private val playBothColorsMoveUseCase: PlayBothColorsMoveUseCase,
    private val playOpponentMoveUseCase: PlayOpponentMoveUseCase,
    private val restartGameUseCase: RestartGameUseCase,
    private val submitSequenceUseCase: SubmitSequenceUseCase,
    private val snackbarManager: SnackbarManager,
) : GameViewModelDelegate,
    BoardViewModelDelegate by boardDelegate {

    private val lockTouch = MutableStateFlow(false)
    private var problemStartedAt: Instant? = null

    /** One result per problem: free moves played after the result must not submit it again */
    private var isResultSubmitted = false

    override fun Game.mapGameActionState(
        onClickReview: () -> Unit,
        onClickNext: () -> Unit,
        onSkipClick: () -> Unit,
    ): GameActionState {
        val submitPending = !option.autoPlay && !isSequenceSubmitted
        return GameActionState(
            validateButton = when {
                submitPending && lastMove != null && !isSubmissionIncomplete -> defaultSubmitButton(::submitSequence)
                submitPending -> defaultSubmitButton(::submitSequence).copy(enabled = false)
                option.autoPlay && outcome == SgfNodeOutcome.NONE -> defaultNextButton(onClickNext).copy(enabled = false)
                else -> defaultNextButton(onClickNext).copy(enabled = true)

            },
            skipButton = when {
                submitPending || option.autoPlay && outcome == SgfNodeOutcome.NONE -> defaultSkipButton(onSkipClick)
                else -> null
            },
            actionButton = when {
                submitPending && lastMove != null -> defaultRestartButton(::reset)
                option.autoPlay && outcome == SgfNodeOutcome.NONE && lastMove != null -> defaultRestartButton(::reset)
                outcome != SgfNodeOutcome.NONE -> defaultReviewButton(onClickReview)
                else -> null
            },
        )
    }

    override fun initialGameActionState(): GameActionState = GameActionState(
        validateButton = defaultNextButton {},
        skipButton = null,
        actionButton = null,
    )

    override fun onClickCell(cell: Cell) {
        val game = gameFlow.value ?: return

        when {
            game.outcome != SgfNodeOutcome.NONE -> playFreeMove(cell, game)
            game.option.autoPlay -> playPlayerMove(cell, game)
            else -> playBothColorsMove(cell, game)
        }
    }

    private fun playBothColorsMove(cell: Cell, game: Game) {
        playBothColorsMoveUseCase(game, cell).handleResult(
            onSuccess = ::updateGame,
            onError = { error ->
                when (error?.code) {
                    THGameError.Code.InvalidMove -> Unit
                    else -> snackbarManager.showError(error)
                }
            },
        )
    }

    private fun playFreeMove(cell: Cell, game: Game) {
        playFreeMoveUseCase(game = game, cell = cell)?.let(::updateGame)
    }

    private fun playPlayerMove(cell: Cell, game: Game) {
        if (lockTouch.value) return
        lockTouch.value = true

        playPlayerMoveUseCase(game, cell).handleResult(
            onSuccess = ::updateGame,
            onError = { error ->
                when (error?.code) {
                    THGameError.Code.InvalidMove, THGameError.Code.WrongPlayerTurn -> Unit
                    else -> snackbarManager.showError(error)
                }
                lockTouch.value = false
            },
        )
    }

    fun reset() {
        gameFlow.value?.let { updateGame(restartGameUseCase(it)) }
    }

    internal fun submitSequence() {
        gameFlow.value?.let { game ->
            updateGame(submitSequenceUseCase(game))
        }
    }

    override suspend fun startTsumego(
        tsumegoId: String,
        gameOption: GameOption,
        source: TsumegoSource,
        boardConfig: BoardConfig?,
    ) {
        isResultSubmitted = false
        loadTsumego(tsumegoId = tsumegoId, option = gameOption, boardConfig = boardConfig, source = source).handleResult(
            onSuccess = { problemStartedAt = Clock.System.now() },
            onError = snackbarManager::showError,
        )
    }

    override suspend fun initObserveGame(
        submitResult: suspend (rawTsumego: RawTsumego, Attempt.Result) -> Unit,
    ) {
        gameFlow.collect { game ->
            if (game == null) return@collect
            lockTouch.value = game.isOpponentTurn
            if (game.isOpponentTurn) playOpponentTurn(game)

            // In manual submission (!autoPlay), outcome != NONE if and only if the sequence was submitted
            val resultShouldBeSubmit = game.outcome != SgfNodeOutcome.NONE

            if (resultShouldBeSubmit && !isResultSubmitted) {
                isResultSubmitted = true
                submitResult(
                    game.sgf,
                    if (game.outcome == SgfNodeOutcome.SUCCESS) Attempt.Result.Success else Attempt.Result.Failure,
                )
            }
        }
    }

    override fun getElapsedTime(): Long =
        problemStartedAt?.let { (Clock.System.now() - it).inWholeMilliseconds } ?: 0L

    private suspend fun playOpponentTurn(game: Game) {
        game.lastMove?.children?.randomOrNull()?.let {
            playOpponentMoveUseCase(game).handleResult(
                onSuccess = { data ->
                    if (data != null) {
                        delay(OPPONENT_TURN_DELAY)
                        updateGame(data)
                    }
                },
                onError = snackbarManager::showError,
            )
        }
    }
}
