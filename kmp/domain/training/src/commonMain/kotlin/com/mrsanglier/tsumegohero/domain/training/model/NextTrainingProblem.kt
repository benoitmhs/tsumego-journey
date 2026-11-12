package com.mrsanglier.tsumegohero.domain.training.model

sealed interface NextTrainingProblem {
    data class UserProblem(
        val tsumegoId: String,
        val collectionId: String,
        val collectionName: String,
    ) : NextTrainingProblem

    /** The studied collection is finished. */
    data class CollectionFinished(val collectionName: String) : NextTrainingProblem

    /** The studied collection has nothing left to play today. */
    data class NothingToday(val collectionName: String) : NextTrainingProblem

    /** No collection is studied in the mode. */
    data object NoCollection : NextTrainingProblem
}
