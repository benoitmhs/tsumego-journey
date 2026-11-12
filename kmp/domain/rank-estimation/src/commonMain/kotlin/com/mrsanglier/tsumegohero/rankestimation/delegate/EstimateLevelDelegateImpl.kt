package com.mrsanglier.tsumegohero.rankestimation.delegate

import com.mrsanglier.tsumegohero.data.model.game.Rank
import com.mrsanglier.tsumegohero.data.model.user.Level
import com.mrsanglier.tsumegohero.rankestimation.model.RankEstimationSearchState
import com.mrsanglier.tsumegohero.rankestimation.model.RankEstimationSearchState.Tier

interface EstimateLevelDelegate {
    fun estimateLevel(searchState: RankEstimationSearchState): Level
}

class EstimateLevelDelegateImpl : EstimateLevelDelegate {

    override fun estimateLevel(searchState: RankEstimationSearchState): Level {
        val index = searchState.brackets[Tier.Classical]?.lastValidated
            ?.let { Rank.entries.indexOf(it) } ?: 0
        return Level(rank = Rank.entries[index.coerceIn(0, Rank.entries.lastIndex)])
    }
}
