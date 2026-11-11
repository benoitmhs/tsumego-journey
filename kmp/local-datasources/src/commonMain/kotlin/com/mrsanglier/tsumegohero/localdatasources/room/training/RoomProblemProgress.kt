package com.mrsanglier.tsumegohero.localdatasources.room.training

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.training.ProblemProgress
import com.mrsanglier.tsumegohero.localdatasources.room.collection.RoomUserTsumego
import kotlinx.datetime.LocalDate

@Entity(
    tableName = "problem_progress",
    primaryKeys = ["mode", "userTsumegoId"],
    foreignKeys = [
        ForeignKey(
            entity = RoomUserTsumego::class,
            parentColumns = ["id"],
            childColumns = ["userTsumegoId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("userTsumegoId")],
)
data class RoomProblemProgress(
    val mode: TrainingMode,
    val userTsumegoId: String,
    val consecutiveSuccess: Int,
    val lastResult: Attempt.Result,
    val lastAttemptDay: LocalDate,
) {
    fun toAppModel(): ProblemProgress = ProblemProgress(
        mode = mode,
        userTsumegoId = userTsumegoId,
        consecutiveSuccess = consecutiveSuccess,
        lastResult = lastResult,
        lastAttemptDay = lastAttemptDay,
    )

    companion object {
        fun fromAppModel(appModel: ProblemProgress): RoomProblemProgress = RoomProblemProgress(
            mode = appModel.mode,
            userTsumegoId = appModel.userTsumegoId,
            consecutiveSuccess = appModel.consecutiveSuccess,
            lastResult = appModel.lastResult,
            lastAttemptDay = appModel.lastAttemptDay,
        )
    }
}
