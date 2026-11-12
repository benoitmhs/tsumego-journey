package com.mrsanglier.tsumegohero.domain.training.delegate

import com.mrsanglier.tsumegohero.domain.training.usecase.ObserveCollectionStudiesUseCase
import com.mrsanglier.tsumegohero.repository.TrainingProgressRepository
import kotlinx.coroutines.flow.first
import kotlin.time.Clock

interface RequeueFinishedCollectionDelegate {
    /** Runs [addProblems]; a finished collection getting new problems goes to the end of its mode pile. */
    suspend fun <T> requeueIfFinished(collectionId: String, addProblems: suspend () -> T): T
}

class RequeueFinishedCollectionDelegateImpl(
    private val observeCollectionStudiesUseCase: ObserveCollectionStudiesUseCase,
    private val trainingProgressRepository: TrainingProgressRepository,
) : RequeueFinishedCollectionDelegate {

    override suspend fun <T> requeueIfFinished(collectionId: String, addProblems: suspend () -> T): T {
        val wasFinished = observeCollectionStudiesUseCase().first()[collectionId]?.isFinished == true
        val result = addProblems()
        if (wasFinished) trainingProgressRepository.restartStudy(collectionId, Clock.System.now())
        return result
    }
}
