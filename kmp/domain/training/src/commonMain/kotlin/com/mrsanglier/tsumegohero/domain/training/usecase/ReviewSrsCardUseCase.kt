package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.core.error.THAppError
import com.mrsanglier.tsumegohero.core.error.toError
import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.training.SrsStatus
import com.mrsanglier.tsumegohero.domain.training.model.SrsReview
import com.mrsanglier.tsumegohero.domain.training.srs.SrsCardRules
import com.mrsanglier.tsumegohero.domain.training.srs.SrsGrade
import com.mrsanglier.tsumegohero.domain.training.srs.SrsSchedulerDelegate
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class ReviewSrsCardUseCase(
    private val scheduler: SrsSchedulerDelegate,
    private val trainingProgressRepository: TrainingProgressRepository,
) {
    /**
     * Reschedules the card of a reviewed reflex problem.
     * @param resolutionTimeMs measured up to the move ending the problem
     */
    suspend operator fun invoke(
        userTsumegoId: String,
        result: Attempt.Result,
        resolutionTimeMs: Long,
    ): THResult<SrsReview> = THResult.catchResult {
        val card = trainingProgressRepository.getCard(userTsumegoId)
            ?: throw THAppError.Code.ObjectNotFound.toError(message = "No card for $userTsumegoId")

        val reviewed = scheduler.review(
            card = card,
            grade = SrsGrade.of(result, resolutionTimeMs),
            today = Clock.System.todayIn(TimeZone.currentSystemDefault()),
        )
        trainingProgressRepository.upsertCard(reviewed)

        SrsReview(
            previousAssimilation = scheduler.assimilation(card),
            assimilation = scheduler.assimilation(reviewed),
            isLearned = reviewed.status == SrsStatus.Learned,
            isLeech = SrsCardRules.isLeech(reviewed),
        )
    }
}
