package com.mrsanglier.tsumegohero.localdatasources.room.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.mrsanglier.tsumegohero.localdatasources.room.model.RankCount
import com.mrsanglier.tsumegohero.localdatasources.room.model.RoomTsumego
import kotlinx.coroutines.flow.Flow

@Dao
interface TsumegoDao {
    @Upsert
    suspend fun upsert(tsumegos: List<RoomTsumego>)

    @Query("SELECT * FROM tsumego")
    fun observeAllGames(): Flow<List<RoomTsumego>>

    @Query("SELECT * FROM tsumego WHERE id = :id LIMIT 1")
    fun observeGame(id: String): Flow<RoomTsumego>

    @Query("SELECT * FROM tsumego WHERE id = :id LIMIT 1")
    suspend fun getGame(id: String): RoomTsumego?

    /** Ids in storage order: attempts live in another database, problems are picked by the domain. */
    @Query("SELECT id FROM tsumego WHERE rank = :rank ORDER BY rowid")
    suspend fun getIdsByRank(rank: String): List<String>

    @Query(
        """
        SELECT
            rank,
            COUNT(*) AS total
        FROM tsumego
        GROUP BY rank
        ORDER BY rank;
    """
    )
    suspend fun countRanks(): List<RankCount>

    @Query("DELETE FROM tsumego")
    suspend fun clean()
}
