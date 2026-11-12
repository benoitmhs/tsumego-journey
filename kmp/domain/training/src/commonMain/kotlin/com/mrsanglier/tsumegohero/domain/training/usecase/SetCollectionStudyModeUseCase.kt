package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.core.error.THAppError
import com.mrsanglier.tsumegohero.core.error.toError
import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.repository.CollectionRepository
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.coroutines.flow.first
import kotlin.time.Clock

class SetCollectionStudyModeUseCase(
    private val collectionRepository: CollectionRepository,
    private val trainingProgressRepository: TrainingProgressRepository,
) {
    /**
     * Studies the collection in [mode] (null: stops studying it). Any change forgets the progress
     * of the previous mode and puts the collection at the end of the [mode] pile.
     */
    suspend operator fun invoke(collectionId: String, mode: TrainingMode?): THResult<Unit> = THResult.catchResult {
        val collection = collectionRepository.observeCollection(collectionId).first()
            ?: throw THAppError.Code.ObjectNotFound.toError(message = "Collection $collectionId not found")
        if (collection.trainingMode == mode) return@catchResult

        trainingProgressRepository.changeStudyMode(
            collectionId = collectionId,
            previousMode = collection.trainingMode,
            mode = mode,
            startedAt = mode?.let { Clock.System.now() },
        )
    }
}
