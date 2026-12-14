package com.mrsanglier.tsumegohero.localdatasources.room.training

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

@Dao
interface TrainingProgressDao {

    // Study mode of the collections

    @Query("UPDATE collection SET trainingMode = :mode, studyStartedAt = :startedAt WHERE id = :collectionId")
    suspend fun updateStudyMode(collectionId: String, mode: TrainingMode?, startedAt: Instant?)

    /** Attributes [mode] to the collection (null: not studied), forgetting the progress of [previousMode]. */
    @Transaction
    suspend fun changeStudyMode(
        collectionId: String,
        previousMode: TrainingMode?,
        mode: TrainingMode?,
        startedAt: Instant?,
    ) {
        when (previousMode) {
            null -> Unit
            TrainingMode.Flash -> deleteCardsOfCollection(collectionId)
            TrainingMode.Classical, TrainingMode.Difficult -> deleteProgressOfCollection(previousMode, collectionId)
        }
        updateStudyMode(collectionId, mode, startedAt)
    }

    /** Moves a studied collection at the end of its mode pile. */
    @Query("UPDATE collection SET studyStartedAt = :startedAt WHERE id = :collectionId AND trainingMode IS NOT NULL")
    suspend fun restartStudy(collectionId: String, startedAt: Instant)

    @Query(
        """
        SELECT
            t.collectionId AS collectionId,
            p.mode AS mode,
            p.consecutiveSuccess AS consecutiveSuccess,
            COUNT(*) AS count
        FROM problem_progress p
        INNER JOIN user_tsumego t ON t.id = p.userTsumegoId
        GROUP BY t.collectionId, p.mode, p.consecutiveSuccess
    """
    )
    fun observeProgressCounts(): Flow<List<RoomCollectionProgressCount>>

    @Query(
        """
        SELECT t.collectionId AS collectionId, c.status AS status, c.intervalDays AS intervalDays, COUNT(*) AS count
        FROM srs_card c
        INNER JOIN user_tsumego t ON t.id = c.userTsumegoId
        GROUP BY t.collectionId, c.status, c.intervalDays
    """
    )
    fun observeStudiedCounts(): Flow<List<RoomCollectionStudiedCount>>

    @Query(
        """
        SELECT p.* FROM problem_progress p
        INNER JOIN user_tsumego t ON t.id = p.userTsumegoId
        WHERE p.mode = :mode AND t.collectionId = :collectionId
    """
    )
    fun observeProgressOfCollection(mode: TrainingMode, collectionId: String): Flow<List<RoomProblemProgress>>

    @Query(
        """
        SELECT c.* FROM srs_card c
        INNER JOIN user_tsumego t ON t.id = c.userTsumegoId
        WHERE t.collectionId = :collectionId
    """
    )
    fun observeCardsOfCollection(collectionId: String): Flow<List<RoomSrsCard>>

    // Problem progress

    @Upsert
    suspend fun upsertProgress(progress: RoomProblemProgress)

    @Query("SELECT * FROM problem_progress WHERE mode = :mode AND userTsumegoId = :userTsumegoId LIMIT 1")
    suspend fun getProgress(mode: TrainingMode, userTsumegoId: String): RoomProblemProgress?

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

    /**
     * Review pile of [day], of one collection or of all ([collectionId] null):
     * overdue first, then the least assimilated (shortest interval).
     */
    @Query(
        """
        SELECT c.userTsumegoId AS userTsumegoId, t.collectionId AS collectionId, col.name AS collectionName
        FROM srs_card c
        INNER JOIN user_tsumego t ON t.id = c.userTsumegoId
        INNER JOIN collection col ON col.id = t.collectionId
        WHERE c.status = 'Active' AND c.dueDay <= :day
        AND (:collectionId IS NULL OR t.collectionId = :collectionId)
        ORDER BY c.dueDay ASC, c.intervalDays ASC
    """
    )
    suspend fun getDueReviews(day: LocalDate, collectionId: String?): List<RoomDueReview>

    @Query("SELECT COUNT(*) FROM srs_card WHERE status = 'Active' AND dueDay <= :day")
    fun observeDueCount(day: LocalDate): Flow<Int>

    @Query(
        """
        SELECT MIN(c.dueDay) FROM srs_card c
        INNER JOIN user_tsumego t ON t.id = c.userTsumegoId
        WHERE c.status = 'Active' AND t.collectionId = :collectionId
    """
    )
    suspend fun getNextDueDay(collectionId: String): LocalDate?

    /** Problems of the collection failed again and again in review. */
    @Query(
        """
        SELECT c.userTsumegoId FROM srs_card c
        INNER JOIN user_tsumego t ON t.id = c.userTsumegoId
        WHERE t.collectionId = :collectionId AND c.lapses >= :minLapses
    """
    )
    fun observeLeechIds(collectionId: String, minLapses: Int): Flow<List<String>>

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

    @Query(
        """
        DELETE FROM srs_card
        WHERE userTsumegoId IN (SELECT id FROM user_tsumego WHERE collectionId = :collectionId)
    """
    )
    suspend fun deleteCardsOfCollection(collectionId: String)

    @Query("DELETE FROM srs_card WHERE userTsumegoId = :userTsumegoId")
    suspend fun deleteCardOfTsumego(userTsumegoId: String)

    /** Forgets every progress of the problem: its content changed, previous results no longer apply. */
    @Transaction
    suspend fun resetTsumego(userTsumegoId: String) {
        deleteProgressOfTsumego(userTsumegoId)
        deleteCardOfTsumego(userTsumegoId)
    }

    // Clean

    @Query("DELETE FROM problem_progress")
    suspend fun cleanProgress()

    @Query("DELETE FROM srs_card")
    suspend fun cleanCards()

    @Transaction
    suspend fun clean() {
        cleanProgress()
        cleanCards()
    }
}
