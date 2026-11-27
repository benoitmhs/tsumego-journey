package com.mrsanglier.tsumegohero.game.reflex

import com.mrsanglier.tsumegohero.game.model.BoardConfig
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mrsanglier.tsumegohero.coreui.navigation.THDestination
import kotlinx.serialization.Serializable

/** @property collectionId the collection studied alone (launched from it), null for the reflex collections pile */
@Serializable
data class ReflexDestination(
    val collectionId: String? = null,
) : THDestination {

    companion object {
        fun composable(
            navGraphBuilder: NavGraphBuilder,
            navScope: ReflexNavScope,
        ) {
            navGraphBuilder.composable<ReflexDestination> {
                ReflexRoute(navScope)
            }
        }
    }
}

data class ReflexNavScope(
    val navigateBack: () -> Unit,
    val navigateToReview: (tsumegoId: String, boardConfig: BoardConfig) -> Unit,
)
