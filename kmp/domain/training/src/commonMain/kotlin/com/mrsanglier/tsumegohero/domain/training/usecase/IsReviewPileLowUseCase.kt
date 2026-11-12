package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.domain.common.Config
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class IsReviewPileLowUseCase(
    private val trainingProgressRepository: TrainingProgressRepository,
) {
    /** True when fewer cards than the daily objective are due in the coming days: time to learn new problems. */
    suspend operator fun invoke(): THResult<Boolean> = THResult.catchResult {
        val horizon = Clock.System.todayIn(TimeZone.currentSystemDefault())
            .plus(Config.Srs.LOW_PILE_DAYS, DateTimeUnit.DAY)
        trainingProgressRepository.getDueReviews(day = horizon).size < Config.DailyObjective.FLASH_TOTAL_OBJECTIVE
    }
}
