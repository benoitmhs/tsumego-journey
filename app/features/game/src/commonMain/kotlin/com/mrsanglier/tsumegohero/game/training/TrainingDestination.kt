package com.mrsanglier.tsumegohero.game.training

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mrsanglier.tsumegohero.coreui.navigation.THDestination
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import kotlinx.serialization.Serializable

/**
 * @property collectionId the collection studied alone (launched from it), null to train from the [trainingMode] pile
 * (its collections, then the bundled database by rank)
 */
@Serializable
data class TrainingDestination(
    val trainingMode: TrainingMode,
    val collectionId: String? = null,
    val autoPlay: Boolean = false,
    val ghost: Boolean = true,
) : THDestination {

    companion object {
        fun composable(
            navGraphBuilder: NavGraphBuilder,
            navScope: TrainingNavScope,
        ) {
            navGraphBuilder.composable<TrainingDestination> {
                TrainingRoute(navScope)
            }
        }
    }
}
