package com.mrsanglier.tsumegohero.domain.training.delegate

import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.training.CollectionProblemSelector
import com.mrsanglier.tsumegohero.domain.training.CollectionSelection
import com.mrsanglier.tsumegohero.repository.CollectionRepository
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

interface SelectCollectionProblemDelegate {
    suspend fun selectCollectionProblem(mode: TrainingMode, collectionId: String): CollectionSelection
}

class SelectCollectionProblemDelegateImpl(
    private val collectionRepository: CollectionRepository,
    private val trainingProgressRepository: TrainingProgressRepository,
) : SelectCollectionProblemDelegate {

    override suspend fun selectCollectionProblem(mode: TrainingMode, collectionId: String): CollectionSelection {
        val timeZone = TimeZone.currentSystemDefault()
        return CollectionProblemSelector.select(
            mode = mode,
            problemIds = collectionRepository.getTsumegoIds(collectionId),
            progress = trainingProgressRepository.getProgressOfCollection(mode, collectionId)
                .associateBy { it.userTsumegoId },
            today = Clock.System.todayIn(timeZone),
            timeZone = timeZone,
        )
    }
}
