package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.training.CollectionSelection
import com.mrsanglier.tsumegohero.domain.training.ProblemProgressRules
import com.mrsanglier.tsumegohero.domain.training.delegate.SelectCollectionProblemDelegate
import com.mrsanglier.tsumegohero.domain.training.delegate.SelectCollectionProblemDelegateImpl
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlin.time.Clock

class RecordCollectionResultUseCase(
    selectCollectionProblemDelegateImpl: SelectCollectionProblemDelegateImpl,
    private val trainingProgressRepository: TrainingProgressRepository,
) : SelectCollectionProblemDelegate by selectCollectionProblemDelegateImpl {

    /**
     * Updates the repetition progress of a problem of a collection studied in precision or depth.
     * @return true when this result finishes the collection
     */
    @Suppress("LongParameterList")
    suspend operator fun invoke(
        mode: TrainingMode,
        collectionId: String,
        userTsumegoId: String,
        result: Attempt.Result,
        resolutionTimeMs: Long,
    ): THResult<Boolean> = THResult.catchResult {
        val progress = ProblemProgressRules.afterAttempt(
            mode = mode,
            userTsumegoId = userTsumegoId,
            previous = trainingProgressRepository.getProgress(mode, userTsumegoId),
            result = result,
            resolutionTimeMs = resolutionTimeMs,
            date = Clock.System.now(),
        )
        trainingProgressRepository.upsertProgress(progress)
        selectCollectionProblem(mode, collectionId) == CollectionSelection.Finished
    }
}
