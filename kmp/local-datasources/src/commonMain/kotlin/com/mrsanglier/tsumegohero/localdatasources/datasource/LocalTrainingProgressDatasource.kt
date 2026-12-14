package com.mrsanglier.tsumegohero.localdatasources.datasource

import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.training.CollectionProgressCount
import com.mrsanglier.tsumegohero.data.model.training.CollectionStudiedCount
import com.mrsanglier.tsumegohero.data.model.training.DueReview
import com.mrsanglier.tsumegohero.data.model.training.ProblemProgress
import com.mrsanglier.tsumegohero.data.model.training.SrsCard
import com.mrsanglier.tsumegohero.localdatasources.room.training.RoomProblemProgress
import com.mrsanglier.tsumegohero.localdatasources.room.training.RoomSrsCard
import com.mrsanglier.tsumegohero.localdatasources.room.training.TrainingProgressDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

class LocalTrainingProgressDatasource(
    private val dao: TrainingProgressDao,
) {
    suspend fun changeStudyMode(
        collectionId: String,
        previousMode: TrainingMode?,
        mode: TrainingMode?,
        startedAt: Instant?,
    ) {
        dao.changeStudyMode(collectionId, previousMode, mode, startedAt)
    }

    suspend fun restartStudy(collectionId: String, startedAt: Instant) {
        dao.restartStudy(collectionId, startedAt)
    }

    fun observeProgressCounts(): Flow<List<CollectionProgressCount>> =
        dao.observeProgressCounts().map { counts -> counts.map { it.toAppModel() } }

    fun observeStudiedCounts(): Flow<List<CollectionStudiedCount>> =
        dao.observeStudiedCounts().map { counts -> counts.map { it.toAppModel() } }

    fun observeProgressOfCollection(mode: TrainingMode, collectionId: String): Flow<List<ProblemProgress>> =
        dao.observeProgressOfCollection(mode, collectionId).map { progress -> progress.map { it.toAppModel() } }

    fun observeCardsOfCollection(collectionId: String): Flow<List<SrsCard>> =
        dao.observeCardsOfCollection(collectionId).map { cards -> cards.map { it.toAppModel() } }

    suspend fun upsertProgress(progress: ProblemProgress) {
        dao.upsertProgress(RoomProblemProgress.fromAppModel(progress))
    }

    suspend fun getProgress(mode: TrainingMode, userTsumegoId: String): ProblemProgress? =
        dao.getProgress(mode, userTsumegoId)?.toAppModel()

    suspend fun getProgressOfCollection(mode: TrainingMode, collectionId: String): List<ProblemProgress> =
        dao.getProgressOfCollection(mode, collectionId).map { it.toAppModel() }

    suspend fun resetCollectionProgress(mode: TrainingMode, collectionId: String) {
        dao.deleteProgressOfCollection(mode, collectionId)
    }

    suspend fun upsertCard(card: SrsCard) {
        dao.upsertCard(RoomSrsCard.fromAppModel(card))
    }

    suspend fun getCard(userTsumegoId: String): SrsCard? =
        dao.getCard(userTsumegoId)?.toAppModel()

    suspend fun getDueReviews(day: LocalDate, collectionId: String?): List<DueReview> =
        dao.getDueReviews(day, collectionId).map { it.toAppModel() }

    fun observeDueCount(day: LocalDate): Flow<Int> =
        dao.observeDueCount(day)

    suspend fun getNextDueDay(collectionId: String): LocalDate? =
        dao.getNextDueDay(collectionId)

    fun observeLeechIds(collectionId: String, minLapses: Int): Flow<List<String>> =
        dao.observeLeechIds(collectionId, minLapses)

    suspend fun getUnstudiedTsumegoIds(collectionId: String): List<String> =
        dao.getUnstudiedTsumegoIds(collectionId)

    suspend fun resetTsumego(userTsumegoId: String) {
        dao.resetTsumego(userTsumegoId)
    }

    suspend fun clean() {
        dao.clean()
    }
}
