package com.mrsanglier.tsumegohero.localdatasources.room.training

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

@Dao
interface TrainingProgressDao {

    // Reference collection

    @Query("SELECT * FROM training_selection WHERE mode = :mode LIMIT 1")
    fun observeSelection(mode: TrainingMode): Flow<RoomTrainingSelection?>

    @Upsert
    suspend fun upsertSelection(selection: RoomTrainingSelection)

    @Query("DELETE FROM training_selection WHERE mode = :mode")
    suspend fun deleteSelection(mode: TrainingMode)

    // Problem progress

    @Upsert
    suspend fun upsertProgress(progress: RoomProblemProgress)

    @Query(
        """
        SELECT p.* FROM problem_progress p
        INNER JOIN user_tsumego t ON t.id = p.userTsumegoId
        WHERE p.mode = :mode AND t.collectionId = :collectionId
    """
    )
    suspend fun getProgressOfCollection(mode: TrainingMode, collectionId: String): List<RoomProblemProgress>

    @Query(
        """
        DELETE FROM problem_progress
        WHERE mode = :mode
        AND userTsumegoId IN (SELECT id FROM user_tsumego WHERE collectionId = :collectionId)
    """
    )
    suspend fun deleteProgressOfCollection(mode: TrainingMode, collectionId: String)

    @Query("DELETE FROM problem_progress WHERE userTsumegoId = :userTsumegoId")
    suspend fun deleteProgressOfTsumego(userTsumegoId: String)

    // Spaced repetition cards

    @Upsert
    suspend fun upsertCard(card: RoomSrsCard)

    @Query("SELECT * FROM srs_card WHERE userTsumegoId = :userTsumegoId LIMIT 1")
    suspend fun getCard(userTsumegoId: String): RoomSrsCard?

    /** Review pile of [day]: overdue first, then the least assimilated (shortest interval). */
    @Query(
        """
        SELECT * FROM srs_card
        WHERE status = 'Active' AND dueDay <= :day
        ORDER BY dueDay ASC, intervalDays ASC
    """
    )
    fun observeDueCards(day: LocalDate): Flow<List<RoomSrsCard>>

    /** Problems of the collection never studied, in display order. */
    @Query(
        """
        SELECT t.id FROM user_tsumego t
        WHERE t.collectionId = :collectionId
        AND t.id NOT IN (SELECT userTsumegoId FROM srs_card)
        ORDER BY t.createdAt ASC
    """
    )
    suspend fun getUnstudiedTsumegoIds(collectionId: String): List<String>

    @Query("DELETE FROM srs_card WHERE userTsumegoId = :userTsumegoId")
    suspend fun deleteCardOfTsumego(userTsumegoId: String)

    /** Forgets every progress of the problem: its content changed, previous results no longer apply. */
    @Transaction
    suspend fun resetTsumego(userTsumegoId: String) {
        deleteProgressOfTsumego(userTsumegoId)
        deleteCardOfTsumego(userTsumegoId)
    }

    // Clean

    @Query("DELETE FROM training_selection")
    suspend fun cleanSelections()

    @Query("DELETE FROM problem_progress")
    suspend fun cleanProgress()

    @Query("DELETE FROM srs_card")
    suspend fun cleanCards()

    @Transaction
    suspend fun clean() {
        cleanSelections()
        cleanProgress()
        cleanCards()
    }
}
