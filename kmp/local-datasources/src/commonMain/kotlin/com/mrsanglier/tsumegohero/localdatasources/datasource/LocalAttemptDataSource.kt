package com.mrsanglier.tsumegohero.localdatasources.datasource

import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.GameContext
import com.mrsanglier.tsumegohero.data.model.game.LibraryAttemptStat
import com.mrsanglier.tsumegohero.data.model.game.Rank
import com.mrsanglier.tsumegohero.localdatasources.room.dao.AttemptDao
import com.mrsanglier.tsumegohero.localdatasources.room.model.RoomAttempt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Instant

class LocalAttemptDataSource(
    private val dao: AttemptDao,
) {
    suspend fun upsert(attempt: Attempt) {
        dao.upsert(RoomAttempt.fromAppModel(attempt))
    }

    fun observeLastSucceedAttempt(): Flow<Attempt?> =
        dao.observeLastSucceedAttempt().map { it?.toAppModel() }

    suspend fun getTsumegoSolvedCount(): Int =
        dao.getTsumegoSolvedCount()

    suspend fun getLibraryAttemptStats(rank: Rank): List<LibraryAttemptStat> =
        dao.getLibraryAttemptStats(rank.rawValue).map {
            LibraryAttemptStat(
                tsumegoId = it.tsumegoId,
                lastSucceeded = it.lastSucceeded,
                lastAttemptDate = it.lastAttemptDate,
            )
        }

    suspend fun getRankEstimationAttempts(): List<Attempt> =
        dao.getRankEstimationAttempts(GameContext.RankEstimation).map { it.toAppModel() }

    fun observeRankEstimationAttempts(): Flow<List<Attempt>> =
        dao.observeRankEstimationAttempts(GameContext.RankEstimation)
            .map { attempts -> attempts.map { it.toAppModel() } }

    fun observeTrainingAttempts(startOfDay: Instant, endOfDay: Instant): Flow<List<Attempt>> =
        dao.observeTrainingAttempts(startOfDay = startOfDay, endOfDay = endOfDay)
            .map { attempts -> attempts.map { it.toAppModel() } }

    fun observeLastAttempts(gameContext: GameContext, limit: Int): Flow<List<Attempt>> =
        dao.observeLastAttempts(gameContext = gameContext, limit = limit).map { attempts -> attempts.map { it.toAppModel() } }

    suspend fun getLastAttempts(gameContext: GameContext, limit: Int): List<Attempt> =
        dao.getLastAttempts(gameContext = gameContext, limit = limit).map { it.toAppModel() }

    suspend fun deleteRankEstimationAttempts() {
        dao.deleteByContext(GameContext.RankEstimation)
    }

    suspend fun clean() {
        dao.clean()
    }
}
