package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.core.error.THAppError
import com.mrsanglier.tsumegohero.core.error.toError
import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.training.CollectionStudyRules
import com.mrsanglier.tsumegohero.domain.training.model.NextStudyProblem
import com.mrsanglier.tsumegohero.repository.CollectionRepository
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.coroutines.flow.first

class GetNextStudyProblemUseCase(
    private val observeCollectionStudiesUseCase: ObserveCollectionStudiesUseCase,
    private val collectionRepository: CollectionRepository,
    private val trainingProgressRepository: TrainingProgressRepository,
) {
    /**
     * Next never studied problem, in display order: a problem left without card (quit before being solved)
     * comes back first.
     * @param collectionId the collection studied alone, null for the first started unfinished reflex collection
     */
    suspend operator fun invoke(collectionId: String?): THResult<NextStudyProblem> = THResult.catchResult {
        if (collectionId != null) {
            val name = collectionName(collectionId)
            val tsumegoId = trainingProgressRepository.getUnstudiedTsumegoIds(collectionId).firstOrNull()
                ?: return@catchResult NextStudyProblem.CollectionFinished(name)
            return@catchResult NextStudyProblem.Problem(tsumegoId, collectionId, name)
        }

        CollectionStudyRules.pile(TrainingMode.Flash, observeCollectionStudiesUseCase().first().values)
            .firstNotNullOfOrNull { study ->
                trainingProgressRepository.getUnstudiedTsumegoIds(study.collectionId).firstOrNull()?.let { id ->
                    NextStudyProblem.Problem(id, study.collectionId, collectionName(study.collectionId))
                }
            }
            ?: NextStudyProblem.NoCollection
    }

    private suspend fun collectionName(collectionId: String): String =
        collectionRepository.observeCollection(collectionId).first()?.name
            ?: throw THAppError.Code.ObjectNotFound.toError(message = "Collection $collectionId not found")
}
