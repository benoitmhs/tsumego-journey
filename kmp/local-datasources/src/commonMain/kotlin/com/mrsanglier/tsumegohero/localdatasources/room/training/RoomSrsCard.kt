package com.mrsanglier.tsumegohero.localdatasources.room.training

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mrsanglier.tsumegohero.data.model.training.SrsCard
import com.mrsanglier.tsumegohero.data.model.training.SrsStatus
import com.mrsanglier.tsumegohero.localdatasources.room.collection.RoomUserTsumego
import kotlinx.datetime.LocalDate

@Entity(
    tableName = "srs_card",
    foreignKeys = [
        ForeignKey(
            entity = RoomUserTsumego::class,
            parentColumns = ["id"],
            childColumns = ["userTsumegoId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("status", "dueDay")],
)
data class RoomSrsCard(
    @PrimaryKey val userTsumegoId: String,
    val status: SrsStatus,
    val intervalDays: Int,
    val dueDay: LocalDate,
    val ease: Double,
    val lapses: Int,
    val lastReviewDay: LocalDate,
) {
    fun toAppModel(): SrsCard = SrsCard(
        userTsumegoId = userTsumegoId,
        status = status,
        intervalDays = intervalDays,
        dueDay = dueDay,
        ease = ease,
        lapses = lapses,
        lastReviewDay = lastReviewDay,
    )

    companion object {
        fun fromAppModel(appModel: SrsCard): RoomSrsCard = RoomSrsCard(
            userTsumegoId = appModel.userTsumegoId,
            status = appModel.status,
            intervalDays = appModel.intervalDays,
            dueDay = appModel.dueDay,
            ease = appModel.ease,
            lapses = appModel.lapses,
            lastReviewDay = appModel.lastReviewDay,
        )
    }
}
