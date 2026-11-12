package com.mrsanglier.tsumegohero.game.delegate

import com.mrsanglier.tsumegohero.data.model.game.Attempt
import com.mrsanglier.tsumegohero.data.model.game.Rank
import com.mrsanglier.tsumegohero.data.model.user.Level
import com.mrsanglier.tsumegohero.domain.common.Config

interface UpdateLevelDelegate {
    fun updateLevel(level: Level, lastAttempts: List<Attempt>): Level?
}

class UpdateLevelDelegateImpl : UpdateLevelDelegate {

    /**
     * @param lastAttempts the most recent ranking attempts, newest first
     * @return the new level, null if the window is not decisive
     */
    override fun updateLevel(
        level: Level,
        lastAttempts: List<Attempt>,
    ): Level? {
        val window = lastAttempts.take(Config.LevelProgression.WINDOW_SIZE)

        // A full window at the current rank only: any attempt at another rank means the rank
        // moved recently, the performance measurement restarts from there
        val isWindowDecisive = window.size == Config.LevelProgression.WINDOW_SIZE
            && window.all { it.rank == level.rank }
        if (!isWindowDecisive) return null

        val successes = window.count { it.isInTimeSuccess() }
        val failures = window.count { it.result != Attempt.Result.Success }

        val successRate = successes.toFloat() / window.size
        val failureRate = failures.toFloat() / window.size
        val targetRankIndex = when {
            successRate >= Config.LevelProgression.PROMOTION_SUCCESS_RATE -> level.rank.index + 1
            failureRate >= Config.LevelProgression.DEMOTION_FAILURE_RATE -> level.rank.index - 1
            else -> null
        }

        return targetRankIndex
            ?.let { Level(rank = rankAt(it)) }
            ?.takeIf { it != level }
    }
}

/** A success counts for the promotion only within the precision time. */
fun Attempt.isInTimeSuccess(): Boolean =
    result == Attempt.Result.Success && resolutionTimeMs <= Config.Game.CLASSICAL_TIME.inWholeMilliseconds

private fun rankAt(index: Int): Rank = Rank.entries[index.coerceIn(0, Rank.entries.lastIndex)]

private val Rank.index: Int get() = Rank.entries.indexOf(this)
