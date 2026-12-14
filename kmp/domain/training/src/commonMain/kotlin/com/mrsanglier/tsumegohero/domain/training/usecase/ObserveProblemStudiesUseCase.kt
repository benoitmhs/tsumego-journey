package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.training.CollectionStudyRules
import com.mrsanglier.tsumegohero.domain.training.model.ProblemStudy
import com.mrsanglier.tsumegohero.domain.training.srs.SrsSchedulerDelegate
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class ObserveProblemStudiesUseCase(
    private val trainingProgressRepository: TrainingProgressRepository,
    private val srsSchedulerDelegate: SrsSchedulerDelegate,
) {
    /** Study state of the problems of a collection studied in [mode], by problem id. Never done ones are left out. */
    operator fun invoke(collectionId: String, mode: TrainingMode): Flow<Map<String, ProblemStudy>> = when (mode) {
        TrainingMode.Flash -> trainingProgressRepository.observeCardsOfCollection(collectionId).map { cards ->
            cards.mapNotNull { card ->
                CollectionStudyRules.problemStudy(card, srsSchedulerDelegate.assimilation(card))
                    ?.let { card.userTsumegoId to it }
            }.toMap()
        }

        TrainingMode.Classical -> trainingProgressRepository.observeProgressOfCollection(mode, collectionId)
            .map { progress ->
                progress.mapNotNull { problem ->
                    CollectionStudyRules.problemStudy(problem)?.let { problem.userTsumegoId to it }
                }.toMap()
            }

        // Depth shows no state per problem
        TrainingMode.Difficult -> flowOf(emptyMap())
    }
}
