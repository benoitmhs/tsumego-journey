package com.mrsanglier.tsumegohero.localdatasources.datasource

import com.mrsanglier.tsumegohero.data.model.collection.CollectionRef
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.training.ProblemProgress
import com.mrsanglier.tsumegohero.data.model.training.SrsCard
import com.mrsanglier.tsumegohero.localdatasources.room.training.RoomProblemProgress
import com.mrsanglier.tsumegohero.localdatasources.room.training.RoomSrsCard
import com.mrsanglier.tsumegohero.localdatasources.room.training.RoomTrainingSelection
import com.mrsanglier.tsumegohero.localdatasources.room.training.TrainingProgressDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

class LocalTrainingProgressDatasource(
    private val dao: TrainingProgressDao,
) {
    fun observeSelection(mode: TrainingMode): Flow<CollectionRef?> =
        dao.observeSelection(mode).map { it?.toAppModel() }

    suspend fun setSelection(mode: TrainingMode, collection: CollectionRef) {
        dao.upsertSelection(RoomTrainingSelection.fromAppModel(mode, collection))
    }

    suspend fun clearSelection(mode: TrainingMode) {
        dao.deleteSelection(mode)
    }

    suspend fun upsertProgress(progress: ProblemProgress) {
        dao.upsertProgress(RoomProblemProgress.fromAppModel(progress))
    }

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

    fun observeDueCards(day: LocalDate): Flow<List<SrsCard>> =
        dao.observeDueCards(day).map { cards -> cards.map { it.toAppModel() } }

    suspend fun getUnstudiedTsumegoIds(collectionId: String): List<String> =
        dao.getUnstudiedTsumegoIds(collectionId)

    suspend fun resetTsumego(userTsumegoId: String) {
        dao.resetTsumego(userTsumegoId)
    }

    suspend fun clean() {
        dao.clean()
    }
}
