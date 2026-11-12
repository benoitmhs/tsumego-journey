package com.mrsanglier.tsumegohero.domain.training.model

import com.mrsanglier.tsumegohero.data.model.game.TrainingMode

/**
 * Where each study mode stands, for the home screen.
 *
 * @property dueReviewCount reflex reviews due today
 * @property currentCollections first collection of each mode pile (reflex: the one being learned)
 */
data class TrainingOverview(
    val dueReviewCount: Int,
    val currentCollections: Map<TrainingMode, StudiedCollection>,
)

data class StudiedCollection(
    val name: String,
    val study: CollectionStudy,
)
