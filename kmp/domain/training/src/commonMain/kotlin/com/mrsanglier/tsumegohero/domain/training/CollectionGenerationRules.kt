package com.mrsanglier.tsumegohero.domain.training

import com.mrsanglier.tsumegohero.data.model.game.Rank
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode

/** Collections generated from the bundled database. */
object CollectionGenerationRules {
    const val MIN_COUNT: Int = 10
    const val MAX_COUNT: Int = 50
    const val COUNT_STEP: Int = 5
    const val DEFAULT_COUNT: Int = 20

    /** Rank proposed without ranking rank. */
    val DEFAULT_RANK: Rank = Rank.`10K`

    /** 2 kyu (ranks go by half kyu): reflex problems easier than the ranking rank, depth ones harder. */
    const val MODE_RANK_OFFSET: Int = 4

    /** Rank proposed for [mode], from the ranking [rank] (or [DEFAULT_RANK]). */
    fun suggestedRank(rank: Rank?, mode: TrainingMode?): Rank {
        val base = Rank.entries.indexOf(rank ?: DEFAULT_RANK)
        val offset = when (mode) {
            TrainingMode.Flash -> -MODE_RANK_OFFSET
            TrainingMode.Difficult -> MODE_RANK_OFFSET
            TrainingMode.Classical, null -> 0
        }
        return Rank.entries[(base + offset).coerceIn(0, Rank.entries.lastIndex)]
    }
}
