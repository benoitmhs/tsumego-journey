package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.training.CollectionStudyRules
import com.mrsanglier.tsumegohero.domain.training.model.StudiedCollection
import com.mrsanglier.tsumegohero.domain.training.model.TrainingOverview
import com.mrsanglier.tsumegohero.repository.CollectionRepository
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class ObserveTrainingOverviewUseCase(
    private val observeCollectionStudiesUseCase: ObserveCollectionStudiesUseCase,
    private val collectionRepository: CollectionRepository,
    private val trainingProgressRepository: TrainingProgressRepository,
) {
    operator fun invoke(): Flow<TrainingOverview> = combine(
        observeCollectionStudiesUseCase(),
        collectionRepository.observeCollections(),
        trainingProgressRepository.observeDueCount(Clock.System.todayIn(TimeZone.currentSystemDefault())),
    ) { studies, summaries, dueCount ->
        val names = summaries.associate { it.collection.id to it.collection.name }
        val currentCollections = TrainingMode.entries.mapNotNull { mode ->
            val study = CollectionStudyRules.pile(mode, studies.values).firstOrNull() ?: return@mapNotNull null
            val name = names[study.collectionId] ?: return@mapNotNull null
            mode to StudiedCollection(name = name, study = study)
        }.toMap()

        TrainingOverview(
            dueReviewCount = dueCount,
            currentCollections = currentCollections,
        )
    }
}
