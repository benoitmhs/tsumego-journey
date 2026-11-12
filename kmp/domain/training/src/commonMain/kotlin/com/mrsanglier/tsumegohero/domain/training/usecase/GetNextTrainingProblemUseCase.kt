package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.core.error.THAppError
import com.mrsanglier.tsumegohero.core.error.toError
import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.training.CollectionSelection
import com.mrsanglier.tsumegohero.domain.training.CollectionStudyRules
import com.mrsanglier.tsumegohero.domain.training.delegate.SelectCollectionProblemDelegate
import com.mrsanglier.tsumegohero.domain.training.delegate.SelectCollectionProblemDelegateImpl
import com.mrsanglier.tsumegohero.domain.training.model.NextTrainingProblem
import com.mrsanglier.tsumegohero.repository.CollectionRepository
import kotlinx.coroutines.flow.first

/** Precision and depth study: user collections only, the bundled database belongs to the ranking. */
class GetNextTrainingProblemUseCase(
    selectCollectionProblemDelegateImpl: SelectCollectionProblemDelegateImpl,
    private val observeCollectionStudiesUseCase: ObserveCollectionStudiesUseCase,
    private val collectionRepository: CollectionRepository,
) : SelectCollectionProblemDelegate by selectCollectionProblemDelegateImpl {

    /**
     * @param collectionId the collection studied alone (launched from the collection), null to study
     * the [mode] pile: its collections first started first
     */
    suspend operator fun invoke(mode: TrainingMode, collectionId: String?): THResult<NextTrainingProblem> =
        THResult.catchResult {
            if (collectionId == null) nextFromPile(mode) else nextFromCollection(mode, collectionId)
        }

    private suspend fun nextFromCollection(mode: TrainingMode, collectionId: String): NextTrainingProblem {
        val name = collectionName(collectionId)
        return when (val selection = selectCollectionProblem(mode, collectionId)) {
            is CollectionSelection.Next -> NextTrainingProblem.UserProblem(selection.userTsumegoId, collectionId, name)
            CollectionSelection.Finished -> NextTrainingProblem.CollectionFinished(name)
            CollectionSelection.NothingToday -> NextTrainingProblem.NothingToday(name)
            CollectionSelection.Empty -> throw THAppError.Code.ObjectNotFound.toError(message = "Empty collection")
        }
    }

    /** First playable problem of the pile; when every collection waits for tomorrow, the first one is named. */
    private suspend fun nextFromPile(mode: TrainingMode): NextTrainingProblem {
        val pile = CollectionStudyRules.pile(mode, observeCollectionStudiesUseCase().first().values)
        val next = pile.firstNotNullOfOrNull { study ->
            (selectCollectionProblem(mode, study.collectionId) as? CollectionSelection.Next)?.let { selection ->
                NextTrainingProblem.UserProblem(
                    tsumegoId = selection.userTsumegoId,
                    collectionId = study.collectionId,
                    collectionName = collectionName(study.collectionId),
                )
            }
        }
        return next
            ?: pile.firstOrNull()?.let { NextTrainingProblem.NothingToday(collectionName(it.collectionId)) }
            ?: NextTrainingProblem.NoCollection
    }

    private suspend fun collectionName(collectionId: String): String =
        collectionRepository.observeCollection(collectionId).first()?.name
            ?: throw THAppError.Code.ObjectNotFound.toError(message = "Collection $collectionId not found")
}
