package com.mrsanglier.tsumegohero.repository

import com.mrsanglier.tsumegohero.data.model.collection.CollectionRef
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.training.ProblemProgress
import com.mrsanglier.tsumegohero.data.model.training.SrsCard
import com.mrsanglier.tsumegohero.localdatasources.datasource.LocalTrainingProgressDatasource
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

/** Reference collections, repetition progress and spaced repetition cards of user problems. */
class TrainingProgressRepository(
    private val localTrainingProgressDatasource: LocalTrainingProgressDatasource,
) {
    fun observeSelection(mode: TrainingMode): Flow<CollectionRef?> =
        localTrainingProgressDatasource.observeSelection(mode)

    suspend fun setSelection(mode: TrainingMode, collection: CollectionRef) {
        localTrainingProgressDatasource.setSelection(mode, collection)
    }

    suspend fun clearSelection(mode: TrainingMode) {
        localTrainingProgressDatasource.clearSelection(mode)
    }

    suspend fun upsertProgress(progress: ProblemProgress) {
        localTrainingProgressDatasource.upsertProgress(progress)
    }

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

    fun observeDueCards(day: LocalDate): Flow<List<SrsCard>> =
        localTrainingProgressDatasource.observeDueCards(day)

    suspend fun getUnstudiedTsumegoIds(collectionId: String): List<String> =
        localTrainingProgressDatasource.getUnstudiedTsumegoIds(collectionId)

    suspend fun resetTsumego(userTsumegoId: String) {
        localTrainingProgressDatasource.resetTsumego(userTsumegoId)
    }

    suspend fun clean() {
        localTrainingProgressDatasource.clean()
    }
}
