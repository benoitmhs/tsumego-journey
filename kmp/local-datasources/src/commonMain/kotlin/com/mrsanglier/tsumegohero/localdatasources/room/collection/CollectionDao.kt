package com.mrsanglier.tsumegohero.localdatasources.room.collection

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {
    @Upsert
    suspend fun upsertCollection(collection: RoomCollection)

    @Query(
        """
        SELECT c.*, COUNT(t.id) AS problemCount
        FROM collection c
        LEFT JOIN user_tsumego t ON t.collectionId = c.id
        GROUP BY c.id
        ORDER BY c.createdAt DESC
    """
    )
    fun observeCollections(): Flow<List<RoomCollectionWithCount>>

    @Query("SELECT * FROM collection WHERE id = :id LIMIT 1")
    fun observeCollection(id: String): Flow<RoomCollection?>

    @Upsert
    suspend fun upsertTsumego(tsumego: RoomUserTsumego)

    @Query("SELECT * FROM user_tsumego WHERE collectionId = :collectionId ORDER BY createdAt ASC")
    fun observeTsumegos(collectionId: String): Flow<List<RoomUserTsumego>>

    @Query("SELECT * FROM user_tsumego WHERE id = :id LIMIT 1")
    fun observeTsumego(id: String): Flow<RoomUserTsumego?>

    @Query("DELETE FROM user_tsumego WHERE id = :id")
    suspend fun deleteTsumegoOnly(id: String)

    @Query("DELETE FROM problem_progress WHERE userTsumegoId = :id")
    suspend fun deleteProgressOfTsumego(id: String)

    @Query("DELETE FROM srs_card WHERE userTsumegoId = :id")
    suspend fun deleteCardOfTsumego(id: String)

    /** Deletes the problem and its training progress (explicitly, without relying on the foreign key cascade). */
    @Transaction
    suspend fun deleteTsumego(id: String) {
        deleteProgressOfTsumego(id)
        deleteCardOfTsumego(id)
        deleteTsumegoOnly(id)
    }

    @Query(
        """
        DELETE FROM problem_progress
        WHERE userTsumegoId IN (SELECT id FROM user_tsumego WHERE collectionId = :collectionId)
    """
    )
    suspend fun deleteProgressOfCollection(collectionId: String)

    @Query(
        """
        DELETE FROM srs_card
        WHERE userTsumegoId IN (SELECT id FROM user_tsumego WHERE collectionId = :collectionId)
    """
    )
    suspend fun deleteCardsOfCollection(collectionId: String)

    @Query("DELETE FROM training_selection WHERE collectionId = :collectionId")
    suspend fun deleteSelectionsOfCollection(collectionId: String)

    @Query("DELETE FROM user_tsumego WHERE collectionId = :collectionId")
    suspend fun deleteTsumegosOfCollection(collectionId: String)

    @Query("DELETE FROM collection WHERE id = :id")
    suspend fun deleteCollectionOnly(id: String)

    /**
     * Deletes the collection, its problems, their training progress and the modes training on it
     * (explicitly, without relying on the foreign key cascade).
     */
    @Transaction
    suspend fun deleteCollection(id: String) {
        deleteProgressOfCollection(id)
        deleteCardsOfCollection(id)
        deleteSelectionsOfCollection(id)
        deleteTsumegosOfCollection(id)
        deleteCollectionOnly(id)
    }

    @Query("DELETE FROM user_tsumego")
    suspend fun cleanTsumegos()

    @Query("DELETE FROM collection")
    suspend fun cleanCollections()

    /** Training progress must be cleaned first, it references the problems. */
    @Transaction
    suspend fun clean() {
        cleanTsumegos()
        cleanCollections()
    }
}
