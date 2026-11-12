package com.mrsanglier.tsumegohero.repository

import com.mrsanglier.tsumegohero.core.extension.dayInterval
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.GameContext
import com.mrsanglier.tsumegohero.data.model.game.LibraryAttemptStat
import com.mrsanglier.tsumegohero.data.model.game.Rank
import com.mrsanglier.tsumegohero.localdatasources.datasource.LocalAttemptDataSource
import kotlinx.coroutines.flow.Flow

class AttemptRepository(
    private val localAttemptDataSource: LocalAttemptDataSource,
) {
    suspend fun upsert(attempt: Attempt) {
        localAttemptDataSource.upsert(attempt)
    }

    fun observeLastSucceedAttempt(): Flow<Attempt?> =
        localAttemptDataSource.observeLastSucceedAttempt()

    suspend fun getTsumegoSolvedCount(): Int =
        localAttemptDataSource.getTsumegoSolvedCount()

    suspend fun getLibraryAttemptStats(rank: Rank): List<LibraryAttemptStat> =
        localAttemptDataSource.getLibraryAttemptStats(rank)

    suspend fun getRankEstimationAttempts(): List<Attempt> =
        localAttemptDataSource.getRankEstimationAttempts()

    fun observeRankEstimationAttempts(): Flow<List<Attempt>> =
        localAttemptDataSource.observeRankEstimationAttempts()

    /** Most recent attempts of [gameContext], newest first. */
    fun observeLastAttempts(gameContext: GameContext, limit: Int): Flow<List<Attempt>> =
        localAttemptDataSource.observeLastAttempts(gameContext = gameContext, limit = limit)

    suspend fun getLastAttempts(gameContext: GameContext, limit: Int): List<Attempt> =
        localAttemptDataSource.getLastAttempts(gameContext = gameContext, limit = limit)

    fun observeTodayTrainingAttempts(): Flow<List<Attempt>> =
        observeTrainingAttemptsOfDay(daysAgo = 0)

    fun observeTrainingAttemptsOfDay(daysAgo: Int): Flow<List<Attempt>> {
        val day = dayInterval(daysAgo)
        return localAttemptDataSource.observeTrainingAttempts(
            startOfDay = day.start,
            endOfDay = day.endExclusive,
        )
    }

    suspend fun deleteRankEstimationAttempts() {
        localAttemptDataSource.deleteRankEstimationAttempts()
    }

    suspend fun clean() {
        localAttemptDataSource.clean()
    }
}
