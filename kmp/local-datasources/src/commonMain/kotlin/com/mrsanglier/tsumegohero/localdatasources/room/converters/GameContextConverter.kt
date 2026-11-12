package com.mrsanglier.tsumegohero.localdatasources.room.converters

import androidx.room.TypeConverter
import com.mrsanglier.tsumegohero.data.model.game.GameContext
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.data.model.game.TrainingPhase

internal const val RankEstimationContext = "RANK_ESTIMATION"
internal const val RankingContext = "RANKING"

/** Stored prefix of every training context, used by `LIKE` queries. */
internal const val TrainingContextPrefix = "TRAINING"
private const val ContextSeparator = ":"

/** Format: `RANK_ESTIMATION`, `RANKING` or `TRAINING:<mode>:<phase>`. */
class GameContextConverter {

    @TypeConverter
    fun fromGameContext(context: GameContext): String = when (context) {
        is GameContext.RankEstimation -> RankEstimationContext
        is GameContext.Ranking -> RankingContext
        is GameContext.Training -> listOf(TrainingContextPrefix, context.trainingMode.name, context.phase.name)
            .joinToString(ContextSeparator)
    }

    @TypeConverter
    fun toGameContext(value: String): GameContext {
        val parts = value.split(ContextSeparator)
        return when (value) {
            RankEstimationContext -> GameContext.RankEstimation
            RankingContext -> GameContext.Ranking
            else -> GameContext.Training(
                trainingMode = TrainingMode.valueOf(parts[1]),
                phase = TrainingPhase.valueOf(parts[2]),
            )
        }
    }
}
