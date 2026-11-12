package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.data.model.training.DueReview
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class GetDueReviewsUseCase(
    private val trainingProgressRepository: TrainingProgressRepository,
) {
    /**
     * Reflex review pile of today, in review order: overdue first, then the least assimilated.
     * @param collectionId the collection reviewed alone, null for every collection
     */
    suspend operator fun invoke(collectionId: String?): THResult<List<DueReview>> = THResult.catchResult {
        trainingProgressRepository.getDueReviews(
            day = Clock.System.todayIn(TimeZone.currentSystemDefault()),
            collectionId = collectionId,
        )
    }
}
