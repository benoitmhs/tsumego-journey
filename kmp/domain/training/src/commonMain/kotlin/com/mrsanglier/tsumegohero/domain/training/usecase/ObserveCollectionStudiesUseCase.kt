package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.domain.training.CollectionStudyRules
import com.mrsanglier.tsumegohero.domain.training.model.CollectionStudy
import com.mrsanglier.tsumegohero.domain.training.srs.SrsSchedulerDelegate
import com.mrsanglier.tsumegohero.repository.CollectionRepository
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveCollectionStudiesUseCase(
    private val collectionRepository: CollectionRepository,
    private val trainingProgressRepository: TrainingProgressRepository,
    private val srsSchedulerDelegate: SrsSchedulerDelegate,
) {
    /** Study state of every studied collection, by collection id. */
    operator fun invoke(): Flow<Map<String, CollectionStudy>> = combine(
        collectionRepository.observeCollections(),
        trainingProgressRepository.observeProgressCounts(),
        trainingProgressRepository.observeStudiedCounts(),
    ) { summaries, progressCounts, studiedCounts ->
        val progressByCollection = progressCounts.groupBy { it.collectionId }
        val studiedByCollection = studiedCounts.groupBy { it.collectionId }
        summaries
            .mapNotNull { summary ->
                val id = summary.collection.id
                CollectionStudyRules.study(
                    summary = summary,
                    progressCounts = progressByCollection[id].orEmpty(),
                    studiedCounts = studiedByCollection[id].orEmpty(),
                    assimilation = srsSchedulerDelegate::assimilation,
                )
            }
            .associateBy { it.collectionId }
    }
}
