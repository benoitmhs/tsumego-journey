package com.mrsanglier.tsumegohero.localdatasources.room.training

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mrsanglier.tsumegohero.data.model.collection.CollectionRef
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.localdatasources.room.collection.RoomCollection

/**
 * Reference collection of a training mode.
 * @property collectionId the user collection, null for the bundled database
 */
@Entity(
    tableName = "training_selection",
    foreignKeys = [
        ForeignKey(
            entity = RoomCollection::class,
            parentColumns = ["id"],
            childColumns = ["collectionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("collectionId")],
)
data class RoomTrainingSelection(
    @PrimaryKey val mode: TrainingMode,
    val collectionId: String?,
) {
    fun toAppModel(): CollectionRef =
        collectionId?.let(CollectionRef::User) ?: CollectionRef.Library

    companion object {
        fun fromAppModel(mode: TrainingMode, collection: CollectionRef): RoomTrainingSelection =
            RoomTrainingSelection(
                mode = mode,
                collectionId = (collection as? CollectionRef.User)?.collectionId,
            )
    }
}
