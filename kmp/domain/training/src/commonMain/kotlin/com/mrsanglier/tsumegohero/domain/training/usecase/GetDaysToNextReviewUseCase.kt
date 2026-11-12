package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class GetDaysToNextReviewUseCase(
    private val trainingProgressRepository: TrainingProgressRepository,
) {
    /** Days before the next review of the collection, null when no card is in review anymore. */
    suspend operator fun invoke(collectionId: String): THResult<Int?> = THResult.catchResult {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        trainingProgressRepository.getNextDueDay(collectionId)?.let { today.daysUntil(it).coerceAtLeast(1) }
    }
}
