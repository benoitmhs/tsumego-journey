package com.mrsanglier.tsumegohero.localdatasources.room.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.GameContext
import com.mrsanglier.tsumegohero.data.model.game.Rank
import com.mrsanglier.tsumegohero.data.model.game.TsumegoRef
import com.mrsanglier.tsumegohero.data.model.game.TsumegoSource
import kotlin.time.Instant

/** No foreign key: the problem lives either in the bundled database or in a user collection. */
@Entity(
    tableName = "attempt",
    indices = [Index("tsumegoSource", "tsumegoId")],
)
data class RoomAttempt(
    @PrimaryKey val id: String,
    val userId: String,
    val tsumegoSource: TsumegoSource,
    val tsumegoId: String,
    val rank: String?,
    val result: Attempt.Result,
    val context: GameContext,
    val date: Instant,
    val resolutionTimeMs: Long,
) {
    fun toAppModel(): Attempt = Attempt(
        id = id,
        userId = userId,
        tsumego = TsumegoRef(source = tsumegoSource, id = tsumegoId),
        rank = rank?.let(Rank::safeValueOf),
        result = result,
        date = date,
        context = context,
        resolutionTimeMs = resolutionTimeMs,
    )

    companion object {
        fun fromAppModel(appModel: Attempt): RoomAttempt = RoomAttempt(
            id = appModel.id,
            userId = appModel.userId,
            tsumegoSource = appModel.tsumego.source,
            tsumegoId = appModel.tsumego.id,
            rank = appModel.rank?.rawValue,
            result = appModel.result,
            date = appModel.date,
            context = appModel.context,
            resolutionTimeMs = appModel.resolutionTimeMs,
        )
    }
}

data class RoomLibraryAttemptStat(
    val tsumegoId: String,
    val lastSucceeded: Boolean,
    val lastAttemptDate: Instant,
)
