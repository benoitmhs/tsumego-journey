package com.mrsanglier.tsumegohero.domain.training.model

/** Next problem to study (reflex), never studied yet. */
sealed interface NextStudyProblem {
    data class Problem(
        val tsumegoId: String,
        val collectionId: String,
        val collectionName: String,
    ) : NextStudyProblem

    /** Every problem of the studied collection is studied. */
    data class CollectionFinished(val collectionName: String) : NextStudyProblem

    /** No reflex collection left to study: the user has to choose one. */
    data object NoCollection : NextStudyProblem
}
