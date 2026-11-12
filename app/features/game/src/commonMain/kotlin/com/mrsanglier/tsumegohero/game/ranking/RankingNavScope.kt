package com.mrsanglier.tsumegohero.game.ranking

import com.mrsanglier.tsumegohero.data.model.game.Rank
import com.mrsanglier.tsumegohero.game.model.BoardConfig

data class RankingNavScope(
    val navigateBack: () -> Unit,
    val navigateToReview: (tsumegoId: String, boardConfig: BoardConfig) -> Unit,
    val navigateToPromotion: (rank: Rank) -> Unit,
    /** Replaces the ranking: the estimation result leads back home. */
    val navigateToRankEstimation: (tsumegoId: String) -> Unit,
)
