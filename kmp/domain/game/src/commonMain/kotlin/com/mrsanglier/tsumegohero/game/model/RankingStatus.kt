package com.mrsanglier.tsumegohero.game.model

import com.mrsanglier.tsumegohero.data.model.game.Rank

/**
 * @property rank ranking rank, null until estimated
 * @property successCount successes in time among the last ranking attempts at [rank]
 * @property windowSize attempts deciding the next promotion or demotion
 */
data class RankingStatus(
    val rank: Rank?,
    val successCount: Int,
    val windowSize: Int,
)
