package com.mrsanglier.tsumegohero.game.ranking

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mrsanglier.tsumegohero.coreui.navigation.THDestination
import kotlinx.serialization.Serializable

@Serializable
data object RankingDestination : THDestination {
    fun composable(
        navGraphBuilder: NavGraphBuilder,
        navScope: RankingNavScope,
    ) {
        navGraphBuilder.composable<RankingDestination> {
            RankingRoute(navScope)
        }
    }
}
