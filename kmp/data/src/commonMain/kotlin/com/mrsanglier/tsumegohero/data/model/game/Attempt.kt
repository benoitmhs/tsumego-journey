package com.mrsanglier.tsumegohero.data.model.game

import kotlin.time.Instant

/**
 * @property rank rank of the problem, only known for the bundled database (user problems have no rank system)
 */
class Attempt(
    val id: String,
    val userId: String,
    val tsumego: TsumegoRef,
    val rank: Rank?,
    val result: Result,
    val date: Instant,
    val context: GameContext,
    val resolutionTimeMs: Long,
) {
    enum class Result {
        Success, Failure, Skip;
    }
}
