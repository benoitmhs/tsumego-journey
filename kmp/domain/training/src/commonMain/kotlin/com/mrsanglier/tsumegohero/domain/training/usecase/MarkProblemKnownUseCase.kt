package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.data.model.training.SrsCard
import com.mrsanglier.tsumegohero.data.model.training.SrsStatus
import com.mrsanglier.tsumegohero.domain.common.Config
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class MarkProblemKnownUseCase(
    private val trainingProgressRepository: TrainingProgressRepository,
) {
    /** "Already known" during study: the problem is neither studied nor reviewed again. */
    suspend operator fun invoke(userTsumegoId: String): THResult<Unit> = THResult.catchResult {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        trainingProgressRepository.upsertCard(
            SrsCard(
                userTsumegoId = userTsumegoId,
                status = SrsStatus.Known,
                intervalDays = Config.Srs.LEARNED_INTERVAL_DAYS,
                dueDay = today,
                ease = Config.Srs.FIRST_SUCCESS_EASE,
                lapses = 0,
                lastReviewDay = today,
            ),
        )
    }
}
