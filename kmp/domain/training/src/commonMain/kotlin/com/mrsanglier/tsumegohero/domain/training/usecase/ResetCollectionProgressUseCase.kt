package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository

class ResetCollectionProgressUseCase(
    private val repository: TrainingProgressRepository,
) {
    /** Restarts the repetition of the collection in the mode, e.g. to train again on a finished collection. */
    suspend operator fun invoke(mode: TrainingMode, collectionId: String): THResult<Unit> =
        THResult.catchResult {
            repository.resetCollectionProgress(mode, collectionId)
        }
}
