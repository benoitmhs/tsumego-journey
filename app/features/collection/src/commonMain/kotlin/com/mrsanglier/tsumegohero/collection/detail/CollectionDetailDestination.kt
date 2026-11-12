package com.mrsanglier.tsumegohero.collection.detail

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mrsanglier.tsumegohero.coreui.navigation.THDestination
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import kotlinx.serialization.Serializable

@Serializable
/** @property collectionName shown in the top bar while the collection loads */
data class CollectionDetailDestination(
    val collectionId: String,
    val collectionName: String? = null,
) : THDestination {

    companion object {
        fun composable(
            navGraphBuilder: NavGraphBuilder,
            navScope: CollectionDetailNavScope,
        ) {
            navGraphBuilder.composable<CollectionDetailDestination> {
                CollectionDetailRoute(navScope)
            }
        }
    }
}

data class CollectionDetailNavScope(
    val navigateBack: () -> Unit,
    /** [tsumegoId] null: entry of a new problem */
    val navigateToTsumegoEdition: (collectionId: String, tsumegoId: String?) -> Unit,
    val navigateToProblem: (collectionId: String, tsumegoId: String) -> Unit,
    val navigateToTraining: (collectionId: String, trainingMode: TrainingMode) -> Unit,
)
