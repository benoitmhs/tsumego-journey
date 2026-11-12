package com.mrsanglier.tsumegohero.data.model.game

sealed interface GameContext {
    data object RankEstimation : GameContext

    /** Ranking on the bundled database: the only context that moves the level. */
    data object Ranking : GameContext

    /** Study of a user collection. */
    data class Training(val trainingMode: TrainingMode, val phase: TrainingPhase) : GameContext
}
