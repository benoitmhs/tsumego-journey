package com.mrsanglier.tsumegohero.localdatasources.room.training

import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.training.CollectionProgressCount
import com.mrsanglier.tsumegohero.data.model.training.CollectionStudiedCount
import com.mrsanglier.tsumegohero.data.model.training.DueReview
import com.mrsanglier.tsumegohero.data.model.training.SrsStatus

data class RoomCollectionProgressCount(
    val collectionId: String,
    val mode: TrainingMode,
    val consecutiveSuccess: Int,
    val count: Int,
) {
    fun toAppModel(): CollectionProgressCount = CollectionProgressCount(
        collectionId = collectionId,
        mode = mode,
        consecutiveSuccess = consecutiveSuccess,
        count = count,
    )
}

data class RoomCollectionStudiedCount(
    val collectionId: String,
    val status: SrsStatus,
    val intervalDays: Int,
    val count: Int,
) {
    fun toAppModel(): CollectionStudiedCount = CollectionStudiedCount(
        collectionId = collectionId,
        status = status,
        intervalDays = intervalDays,
        count = count,
    )
}

data class RoomDueReview(
    val userTsumegoId: String,
    val collectionId: String,
    val collectionName: String,
) {
    fun toAppModel(): DueReview = DueReview(
        userTsumegoId = userTsumegoId,
        collectionId = collectionId,
        collectionName = collectionName,
    )
}
