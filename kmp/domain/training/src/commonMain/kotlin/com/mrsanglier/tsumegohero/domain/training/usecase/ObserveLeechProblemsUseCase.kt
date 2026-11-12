package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.domain.common.Config
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveLeechProblemsUseCase(
    private val trainingProgressRepository: TrainingProgressRepository,
) {
    /** Problems of the collection failed again and again in review: they deserve a closer look. */
    operator fun invoke(collectionId: String): Flow<Set<String>> =
        trainingProgressRepository.observeLeechIds(collectionId, Config.Srs.LEECH_LAPSES).map { it.toSet() }
}
