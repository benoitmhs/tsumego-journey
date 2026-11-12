package com.mrsanglier.tsumegohero.localdatasources.room.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mrsanglier.tsumegohero.data.model.game.GameContext
import com.mrsanglier.tsumegohero.localdatasources.room.model.RoomAttempt
import com.mrsanglier.tsumegohero.localdatasources.room.model.RoomLibraryAttemptStat
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

@Dao
interface AttemptDao {
    @Upsert
    suspend fun upsert(attempt: RoomAttempt)

    @Query("SELECT * FROM attempt WHERE result = 'Success' ORDER BY date DESC LIMIT 1")
    fun observeLastSucceedAttempt(): Flow<RoomAttempt?>

    @Query(
        """
        SELECT COUNT(*) FROM (
            SELECT DISTINCT tsumegoSource, tsumegoId FROM attempt WHERE result = 'Success'
        )
    """
    )
    suspend fun getTsumegoSolvedCount(): Int

    /**
     * One row per attempted problem of the bundled database at [rank].
     * With MAX(date), SQLite takes the bare `result` from the most recent attempt.
     */
    @Query(
        """
        SELECT
            tsumegoId,
            result = 'Success' AS lastSucceeded,
            MAX(date) AS lastAttemptDate
        FROM attempt
        WHERE tsumegoSource = 'Library' AND rank = :rank
        GROUP BY tsumegoId
    """
    )
    suspend fun getLibraryAttemptStats(rank: String): List<RoomLibraryAttemptStat>

    @Query("SELECT * FROM attempt WHERE context = :gameContext ORDER BY date ASC")
    suspend fun getRankEstimationAttempts(gameContext: GameContext): List<RoomAttempt>

    @Query("SELECT * FROM attempt WHERE context = :gameContext ORDER BY date ASC")
    fun observeRankEstimationAttempts(gameContext: GameContext): Flow<List<RoomAttempt>>

    @Query(
        """
        SELECT * FROM attempt
        WHERE (context LIKE 'TRAINING:%' OR context = 'RANKING')
        AND date >= :startOfDay
        AND date < :endOfDay
        ORDER BY date ASC
    """
    )
    fun observeTrainingAttempts(startOfDay: Instant, endOfDay: Instant): Flow<List<RoomAttempt>>

    @Query("SELECT * FROM attempt WHERE context = :gameContext ORDER BY date DESC LIMIT :limit")
    fun observeLastAttempts(gameContext: GameContext, limit: Int): Flow<List<RoomAttempt>>

    @Query("SELECT * FROM attempt WHERE context = :gameContext ORDER BY date DESC LIMIT :limit")
    suspend fun getLastAttempts(gameContext: GameContext, limit: Int): List<RoomAttempt>

    @Query("DELETE FROM attempt WHERE context = :gameContext")
    suspend fun deleteByContext(gameContext: GameContext)

    @Query("DELETE FROM attempt")
    suspend fun clean()
}
