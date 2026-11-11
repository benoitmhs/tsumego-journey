package com.mrsanglier.tsumegohero.domain.common.delegate

import com.mrsanglier.tsumegohero.data.model.game.Rank
import com.mrsanglier.tsumegohero.data.model.game.RawTsumego
import com.mrsanglier.tsumegohero.domain.common.utils.LibraryTsumegoSelector
import com.mrsanglier.tsumegohero.repository.AttemptRepository
import com.mrsanglier.tsumegohero.repository.TsumegoRepository

interface GetNextTsumegoFromRankDelegate {
    suspend fun getNextTsumegoFromRank(rank: Rank): RawTsumego?
    suspend fun getRandomNeverAttemptedId(rank: Rank): String?
}

class GetNextTsumegoFromRankDelegateImpl(
    private val tsumegoRepository: TsumegoRepository,
    private val attemptRepository: AttemptRepository,
) : GetNextTsumegoFromRankDelegate {

    override suspend fun getNextTsumegoFromRank(rank: Rank): RawTsumego? {
        val id = LibraryTsumegoSelector.nextForTraining(
            candidateIds = tsumegoRepository.getIdsByRank(rank),
            stats = attemptRepository.getLibraryAttemptStats(rank),
        ) ?: return null
        return tsumegoRepository.getGame(id)
    }

    override suspend fun getRandomNeverAttemptedId(rank: Rank): String? =
        LibraryTsumegoSelector.randomNeverAttempted(
            candidateIds = tsumegoRepository.getIdsByRank(rank),
            stats = attemptRepository.getLibraryAttemptStats(rank),
        )
}
