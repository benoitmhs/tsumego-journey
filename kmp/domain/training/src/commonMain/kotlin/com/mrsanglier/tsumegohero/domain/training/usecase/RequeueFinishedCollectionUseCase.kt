package com.mrsanglier.tsumegohero.domain.training.usecase

import com.mrsanglier.tsumegohero.domain.training.delegate.RequeueFinishedCollectionDelegate
import com.mrsanglier.tsumegohero.domain.training.delegate.RequeueFinishedCollectionDelegateImpl

class RequeueFinishedCollectionUseCase(
    requeueFinishedCollectionDelegateImpl: RequeueFinishedCollectionDelegateImpl,
) : RequeueFinishedCollectionDelegate by requeueFinishedCollectionDelegateImpl {

    /** Wraps problems added to the collection: a finished collection goes to the end of its mode pile. */
    suspend operator fun <T> invoke(collectionId: String, addProblems: suspend () -> T): T =
        requeueIfFinished(collectionId, addProblems)
}
