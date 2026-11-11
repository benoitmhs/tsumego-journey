package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.data.model.collection.CollectionRef
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.training.TrainingCollectionRules
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository

class SetTrainingCollectionUseCase(
    private val repository: TrainingProgressRepository,
) {
    suspend operator fun invoke(mode: TrainingMode, collection: CollectionRef): THResult<Unit> =
        THResult.catchResult {
            require(TrainingCollectionRules.isAllowed(mode, collection)) {
                "$collection can't be the reference collection of $mode"
            }
            repository.setSelection(mode, collection)
        }
}
