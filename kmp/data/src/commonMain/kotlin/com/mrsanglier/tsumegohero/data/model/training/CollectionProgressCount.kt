package com.mrsanglier.tsumegohero.data.model.training

import com.mrsanglier.tsumegohero.data.model.game.TrainingMode

/** Number of problems of a collection having [consecutiveSuccess] in [mode]. */
data class CollectionProgressCount(
    val collectionId: String,
    val mode: TrainingMode,
    val consecutiveSuccess: Int,
    val count: Int,
)

/** Number of problems of a collection having a spaced repetition card in [status] (studied at least once). */
data class CollectionStudiedCount(
    val collectionId: String,
    val status: SrsStatus,
    val count: Int,
)

/** A reflex problem to review today. */
data class DueReview(
    val userTsumegoId: String,
    val collectionId: String,
    val collectionName: String,
)
