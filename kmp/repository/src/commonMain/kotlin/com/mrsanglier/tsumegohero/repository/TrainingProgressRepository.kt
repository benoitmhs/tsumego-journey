package com.mrsanglier.tsumegohero.repository

import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.training.CollectionProgressCount
import com.mrsanglier.tsumegohero.data.model.training.CollectionStudiedCount
import com.mrsanglier.tsumegohero.data.model.training.DueReview
import com.mrsanglier.tsumegohero.data.model.training.ProblemProgress
import com.mrsanglier.tsumegohero.data.model.training.SrsCard
import com.mrsanglier.tsumegohero.localdatasources.datasource.LocalTrainingProgressDatasource
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

/** Study mode of the collections, repetition progress and spaced repetition cards of user problems. */
class TrainingProgressRepository(
    private val localTrainingProgressDatasource: LocalTrainingProgressDatasource,
) {
    suspend fun changeStudyMode(
        collectionId: String,
        previousMode: TrainingMode?,
        mode: TrainingMode?,
        startedAt: Instant?,
    ) {
        localTrainingProgressDatasource.changeStudyMode(collectionId, previousMode, mode, startedAt)
    }

    suspend fun restartStudy(collectionId: String, startedAt: Instant) {
        localTrainingProgressDatasource.restartStudy(collectionId, startedAt)
    }

    fun observeProgressCounts(): Flow<List<CollectionProgressCount>> =
        localTrainingProgressDatasource.observeProgressCounts()

    fun observeStudiedCounts(): Flow<List<CollectionStudiedCount>> =
        localTrainingProgressDatasource.observeStudiedCounts()

    fun observeProgressOfCollection(mode: TrainingMode, collectionId: String): Flow<List<ProblemProgress>> =
        localTrainingProgressDatasource.observeProgressOfCollection(mode, collectionId)

    fun observeCardsOfCollection(collectionId: String): Flow<List<SrsCard>> =
        localTrainingProgressDatasource.observeCardsOfCollection(collectionId)

    suspend fun upsertProgress(progress: ProblemProgress) {
        localTrainingProgressDatasource.upsertProgress(progress)
    }

    suspend fun getProgress(mode: TrainingMode, userTsumegoId: String): ProblemProgress? =
        localTrainingProgressDatasource.getProgress(mode, userTsumegoId)

    suspend fun getProgressOfCollection(mode: TrainingMode, collectionId: String): List<ProblemProgress> =
        localTrainingProgressDatasource.getProgressOfCollection(mode, collectionId)

    suspend fun resetCollectionProgress(mode: TrainingMode, collectionId: String) {
        localTrainingProgressDatasource.resetCollectionProgress(mode, collectionId)
    }

    suspend fun upsertCard(card: SrsCard) {
        localTrainingProgressDatasource.upsertCard(card)
    }

    suspend fun getCard(userTsumegoId: String): SrsCard? =
        localTrainingProgressDatasource.getCard(userTsumegoId)

    /** Review pile of [day], of one collection or of all ([collectionId] null), in review order. */
    suspend fun getDueReviews(day: LocalDate, collectionId: String? = null): List<DueReview> =
        localTrainingProgressDatasource.getDueReviews(day, collectionId)

    /** Cards due on [day] or before, all collections. */
    fun observeDueCount(day: LocalDate): Flow<Int> =
        localTrainingProgressDatasource.observeDueCount(day)

    /** Next review day of the collection, null without card in review. */
    suspend fun getNextDueDay(collectionId: String): LocalDate? =
        localTrainingProgressDatasource.getNextDueDay(collectionId)

    fun observeLeechIds(collectionId: String, minLapses: Int): Flow<List<String>> =
        localTrainingProgressDatasource.observeLeechIds(collectionId, minLapses)

    suspend fun getUnstudiedTsumegoIds(collectionId: String): List<String> =
        localTrainingProgressDatasource.getUnstudiedTsumegoIds(collectionId)

    suspend fun resetTsumego(userTsumegoId: String) {
        localTrainingProgressDatasource.resetTsumego(userTsumegoId)
    }

    suspend fun clean() {
        localTrainingProgressDatasource.clean()
    }
}
