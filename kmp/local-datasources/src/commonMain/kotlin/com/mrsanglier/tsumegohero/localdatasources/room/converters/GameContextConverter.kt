package com.mrsanglier.tsumegohero.localdatasources.room.converters

import androidx.room.TypeConverter
import com.mrsanglier.tsumegohero.data.model.game.GameContext
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.game.TrainingPhase

internal const val RANK_ESTIMATION = "RANK_ESTIMATION"

/** Stored prefix of every training context, used by `LIKE` queries. */
internal const val TRAINING = "TRAINING"
private const val SEPARATOR = ":"

/** Format: `RANK_ESTIMATION` or `TRAINING:<mode>:<phase>`. */
class GameContextConverter {

    @TypeConverter
    fun fromGameContext(context: GameContext): String = when (context) {
        is GameContext.RankEstimation -> RANK_ESTIMATION
        is GameContext.Training -> listOf(TRAINING, context.trainingMode.name, context.phase.name)
            .joinToString(SEPARATOR)
    }

    @TypeConverter
    fun toGameContext(value: String): GameContext {
        if (value == RANK_ESTIMATION) return GameContext.RankEstimation
        val (_, mode, phase) = value.split(SEPARATOR)
        return GameContext.Training(
            trainingMode = TrainingMode.valueOf(mode),
            phase = TrainingPhase.valueOf(phase),
        )
    }
}
