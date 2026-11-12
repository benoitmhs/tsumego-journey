package com.mrsanglier.tsumegohero.domain.common.delegate

import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.GameContext
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.objective.DailyObjective
import com.mrsanglier.tsumegohero.domain.common.Config
import com.mrsanglier.tsumegohero.repository.AttemptRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import com.mrsanglier.tsumegohero.data.model.game.TrainingPhase
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlin.collections.plus

interface ObserveDailyObjectiveDelegate {
    fun observeDailyObjective(daysAgo: Int = 0): Flow<DailyObjective>
}

class ObserveDailyObjectiveDelegateImpl(
    private val attemptRepository: AttemptRepository,
    private val trainingProgressRepository: TrainingProgressRepository,
) : ObserveDailyObjectiveDelegate {

    /**
     * The reflex objective grows with the review pile: max(20, reviews done + cards still due).
     * Reviews done are counted, otherwise the objective would shrink with each review.
     * Past days only know the reviews done.
     */
    override fun observeDailyObjective(daysAgo: Int): Flow<DailyObjective> = combine(
        attemptRepository.observeTrainingAttemptsOfDay(daysAgo),
        if (daysAgo == 0) {
            trainingProgressRepository.observeDueCount(Clock.System.todayIn(TimeZone.currentSystemDefault()))
        } else {
            flowOf(0)
        },
    ) { attempts, dueCount ->
            val flashAttempts = attempts.filterByTrainingMode(TrainingMode.Flash)
            val reviewsDone = flashAttempts.count {
                (it.context as? GameContext.Training)?.phase == TrainingPhase.Review
            }
            val flashObjective = maxOf(Config.DailyObjective.FLASH_TOTAL_OBJECTIVE, reviewsDone + dueCount)
            val flashs = flashAttempts.take(flashObjective)
            val classicals = attempts.filterByTrainingMode(TrainingMode.Classical)
                .take(Config.DailyObjective.CLASSICAL_TOTAL_OBJECTIVE)
            val difficults = attempts.filterByTrainingMode(TrainingMode.Difficult)
                .take(Config.DailyObjective.DIFFICULT_TOTAL_OBJECTIVE)
            val rankings = attempts.filter { it.context == GameContext.Ranking }
                .take(Config.DailyObjective.RANKING_TOTAL_OBJECTIVE)

            val remainingFlash = flashObjective - flashs.count()
            val remainingClassical = Config.DailyObjective.CLASSICAL_TOTAL_OBJECTIVE - classicals.count()
            val remainingDifficult = Config.DailyObjective.DIFFICULT_TOTAL_OBJECTIVE - difficults.count()
            val remainingRanking = Config.DailyObjective.RANKING_TOTAL_OBJECTIVE - rankings.count()

            DailyObjective(
                flashProblemResults = flashs + List(remainingFlash) { null },
                classicalProblemResults = classicals + List(remainingClassical) { null },
                difficultProblemResults = difficults + List(remainingDifficult) { null },
                rankingProblemResults = rankings + List(remainingRanking) { null },
            )
        }
            .distinctUntilChanged { old, new ->
                // The reflex objective size follows the review pile
                old.flashProblemResults.size == new.flashProblemResults.size &&
                    old.flashProblemResults.filterNotNull().count() == new.flashProblemResults.filterNotNull().count() &&
                    old.classicalProblemResults.filterNotNull().count() == new.classicalProblemResults.filterNotNull().count() &&
                    old.difficultProblemResults.filterNotNull().count() == new.difficultProblemResults.filterNotNull().count() &&
                    old.rankingProblemResults.filterNotNull().count() == new.rankingProblemResults.filterNotNull().count()
            }

    private fun List<Attempt>.filterByTrainingMode(trainingMode: TrainingMode): List<Attempt> =
        filter { (it.context as? GameContext.Training)?.trainingMode == trainingMode }
}