package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository

class IsCollectionStudiedUseCase(
    private val trainingProgressRepository: TrainingProgressRepository,
) {
    /** True when every problem of the collection was studied (in the review pile, learned or already known). */
    suspend operator fun invoke(collectionId: String): THResult<Boolean> = THResult.catchResult {
        trainingProgressRepository.getUnstudiedTsumegoIds(collectionId).isEmpty()
    }
}
