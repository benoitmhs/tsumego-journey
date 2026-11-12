package com.mrsanglier.tsumegohero.game.usecase

import com.mrsanglier.tsumegohero.data.model.game.GameContext
import com.mrsanglier.tsumegohero.domain.common.Config
import com.mrsanglier.tsumegohero.game.delegate.isInTimeSuccess
import com.mrsanglier.tsumegohero.game.model.RankingStatus
import com.mrsanglier.tsumegohero.repository.AttemptRepository
import com.mrsanglier.tsumegohero.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class ObserveRankingStatusUseCase(
    private val userRepository: UserRepository,
    private val attemptRepository: AttemptRepository,
) {
    /** Progress toward the next promotion: successes in time at the current rank, in the decision window. */
    operator fun invoke(): Flow<RankingStatus> = combine(
        userRepository.observeUser().map { it?.level?.rank }.distinctUntilChanged(),
        attemptRepository.observeLastAttempts(GameContext.Ranking, Config.LevelProgression.WINDOW_SIZE),
    ) { rank, lastAttempts ->
        RankingStatus(
            rank = rank,
            successCount = lastAttempts
                .takeWhile { it.rank == rank }
                .count { it.isInTimeSuccess() },
            windowSize = Config.LevelProgression.WINDOW_SIZE,
        )
    }.distinctUntilChanged()
}
