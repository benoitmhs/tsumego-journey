package com.mrsanglier.tsumegohero.game.usecase

import com.mrsanglier.tsumegohero.core.error.THAppError
import com.mrsanglier.tsumegohero.core.error.toError
import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.GameContext
import com.mrsanglier.tsumegohero.data.model.game.Rank
import com.mrsanglier.tsumegohero.data.model.game.RawTsumego
import com.mrsanglier.tsumegohero.data.model.game.TsumegoRef
import com.mrsanglier.tsumegohero.data.model.game.TsumegoSource
import com.mrsanglier.tsumegohero.data.model.objective.DailyObjective
import com.mrsanglier.tsumegohero.data.model.user.Level
import com.mrsanglier.tsumegohero.data.model.user.User
import com.mrsanglier.tsumegohero.domain.common.Config
import com.mrsanglier.tsumegohero.domain.common.delegate.ObserveDailyObjectiveDelegate
import com.mrsanglier.tsumegohero.domain.common.delegate.ObserveDailyObjectiveDelegateImpl
import com.mrsanglier.tsumegohero.game.delegate.UpdateLevelDelegate
import com.mrsanglier.tsumegohero.game.delegate.UpdateLevelDelegateImpl
import com.mrsanglier.tsumegohero.repository.AttemptRepository
import com.mrsanglier.tsumegohero.repository.UserRepository
import kotlinx.coroutines.flow.first
import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * @property promotion new ranking rank when the result promoted the user
 */
data class SendGameResultData(
    val promotion: Rank?,
    val dailyStreakNotif: Int?,
)

class SendGameResultUseCase(
    updateLevelDelegateImpl: UpdateLevelDelegateImpl,
    observeDailyObjectiveDelegateImpl: ObserveDailyObjectiveDelegateImpl,
    private val userRepository: UserRepository,
    private val attemptRepository: AttemptRepository,
) : UpdateLevelDelegate by updateLevelDelegateImpl,
    ObserveDailyObjectiveDelegate by observeDailyObjectiveDelegateImpl {

    @OptIn(ExperimentalUuidApi::class)
    /**
     * Records the attempt and updates the user stats. The level and the problem streak only follow
     * the ranking ([GameContext.Ranking]) on the bundled database.
     */
    suspend operator fun invoke(
        result: Attempt.Result,
        tsumego: RawTsumego,
        gameContext: GameContext,
        resolutionTimeMs: Long,
        source: TsumegoSource = TsumegoSource.Library,
    ): THResult<SendGameResultData> = THResult.catchResult {
        val user = userRepository.observeUser().first()
            ?: throw THAppError.Code.ObjectNotFound.toError("User not found")

        val newAttempt = Attempt(
            id = Uuid.random().toString(),
            userId = user.userId,
            tsumego = TsumegoRef(source = source, id = tsumego.id),
            // User problems have no rank system
            rank = tsumego.rank.takeIf { source == TsumegoSource.Library },
            result = result,
            date = Clock.System.now(),
            resolutionTimeMs = resolutionTimeMs,
            context = gameContext,
        )
        attemptRepository.upsert(newAttempt)

        val dailyObjective = observeDailyObjective().first()

        val isRankTraining = gameContext == GameContext.Ranking
        val updatedUser = when {
            result == Attempt.Result.Success && isRankTraining -> user.copy(
                problemStreak = user.problemStreak + 1,
                nbTsumegoSolved = attemptRepository.getTsumegoSolvedCount(),
            )

            result == Attempt.Result.Success -> user.copy(
                nbTsumegoSolved = attemptRepository.getTsumegoSolvedCount(),
            )

            // Reset problem streak
            isRankTraining -> user.copy(problemStreak = 0)
            else -> user
        }
            .withUpdatedDailyStreak(dailyObjective, newAttempt.id)
            .withUpdatedLevel(gameContext)

        userRepository.upsert(updatedUser)

        SendGameResultData(
            dailyStreakNotif = updatedUser.dailyStreak.takeIf { it > user.dailyStreak },
            promotion = updatedUser.level?.rank
                ?.takeIf { it > (user.level?.rank ?: Rank.entries.first()) },
        )
    }

    private suspend fun User.withUpdatedDailyStreak(
        dailyObjective: DailyObjective,
        currentAttemptId: String,
    ): User {
        val justCompleted = dailyObjective.isComplete() && dailyObjective.contains(currentAttemptId)
        if (!justCompleted) return this

        val yesterdayObjective = observeDailyObjective(daysAgo = 1).first()
        val newDailyStreak = if (yesterdayObjective.isComplete()) dailyStreak + 1 else 1
        return copy(
            dailyStreak = newDailyStreak,
            bestDailyStreak = maxOf(newDailyStreak, bestDailyStreak),
        )
    }

    private fun DailyObjective.isComplete(): Boolean =
        flashProblemResults.none { it == null } &&
            classicalProblemResults.none { it == null } &&
            difficultProblemResults.none { it == null } &&
            rankingProblemResults.none { it == null }

    private fun DailyObjective.contains(attemptId: String): Boolean =
        (flashProblemResults + classicalProblemResults + difficultProblemResults + rankingProblemResults)
            .any { it?.id == attemptId }

    private suspend fun User.withUpdatedLevel(gameContext: GameContext): User {
        if (gameContext != GameContext.Ranking) return this
        val currentLevel = level ?: return this

        val lastAttempts = attemptRepository.getLastAttempts(
            gameContext = gameContext,
            limit = Config.LevelProgression.WINDOW_SIZE,
        )
        val updatedLevel: Level = updateLevel(
            level = currentLevel,
            lastAttempts = lastAttempts,
        ) ?: return this

        return copy(level = updatedLevel)
    }
}
