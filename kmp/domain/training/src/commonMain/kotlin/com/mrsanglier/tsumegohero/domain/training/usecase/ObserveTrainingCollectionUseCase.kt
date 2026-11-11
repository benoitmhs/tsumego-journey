package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.data.model.collection.CollectionRef
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.coroutines.flow.Flow

class ObserveTrainingCollectionUseCase(
    private val repository: TrainingProgressRepository,
) {
    /** Reference collection of the mode, null when none is chosen yet. */
    operator fun invoke(mode: TrainingMode): Flow<CollectionRef?> =
        repository.observeSelection(mode)
}
