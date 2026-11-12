package com.mrsanglier.tsumegohero.game.model

import com.mrsanglier.tsumegohero.data.model.game.Rank

sealed interface NextRankingProblem {
    data class Problem(val tsumegoId: String, val rank: Rank) : NextRankingProblem

    /** The rank is not estimated yet. */
    data object RankRequired : NextRankingProblem
}
