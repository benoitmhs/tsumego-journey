package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.training.SrsCard
import com.mrsanglier.tsumegohero.domain.training.srs.SrsGrade
import com.mrsanglier.tsumegohero.domain.training.srs.SrsSchedulerDelegate
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class CreateSrsCardUseCase(
    private val scheduler: SrsSchedulerDelegate,
    private val trainingProgressRepository: TrainingProgressRepository,
) {
    /**
     * Puts a studied problem in the review pile, once solved.
     * @param firstResult result of the first attempt of the study: it sets the first interval
     */
    suspend operator fun invoke(
        userTsumegoId: String,
        firstResult: Attempt.Result,
        resolutionTimeMs: Long,
    ): THResult<SrsCard> = THResult.catchResult {
        val card = scheduler.firstCard(
            userTsumegoId = userTsumegoId,
            firstGrade = SrsGrade.of(firstResult, resolutionTimeMs),
            today = Clock.System.todayIn(TimeZone.currentSystemDefault()),
        )
        trainingProgressRepository.upsertCard(card)
        card
    }
}
