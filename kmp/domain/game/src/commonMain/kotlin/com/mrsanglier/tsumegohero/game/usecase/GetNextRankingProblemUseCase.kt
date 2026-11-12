package com.mrsanglier.tsumegohero.game.usecase

import com.mrsanglier.tsumegohero.core.error.THAppError
import com.mrsanglier.tsumegohero.core.error.toError
import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.domain.common.delegate.GetNextTsumegoFromRankDelegate
import com.mrsanglier.tsumegohero.domain.common.delegate.GetNextTsumegoFromRankDelegateImpl
import com.mrsanglier.tsumegohero.game.model.NextRankingProblem
import com.mrsanglier.tsumegohero.repository.UserRepository
import kotlinx.coroutines.flow.first

class GetNextRankingProblemUseCase(
    getNextTsumegoFromRankDelegateImpl: GetNextTsumegoFromRankDelegateImpl,
    private val userRepository: UserRepository,
) : GetNextTsumegoFromRankDelegate by getNextTsumegoFromRankDelegateImpl {

    /** Problem of the bundled database at the user rank: never done first, then failed, then the oldest attempted. */
    suspend operator fun invoke(): THResult<NextRankingProblem> = THResult.catchResult {
        val rank = userRepository.observeUser().first()?.level?.rank
            ?: return@catchResult NextRankingProblem.RankRequired
        val tsumego = getNextTsumegoFromRank(rank)
            ?: throw THAppError.Code.ObjectNotFound.toError(message = "No tsumego found at $rank")
        NextRankingProblem.Problem(tsumegoId = tsumego.id, rank = rank)
    }
}
