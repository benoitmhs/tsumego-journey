package com.mrsanglier.tsumegohero.dashboard.navigation

import com.mrsanglier.tsumegohero.data.model.game.TrainingMode

data class DashboardNavScope(
    /** [collectionId] null: training from the mode pile */
    val navigateToTraining: (trainingMode: TrainingMode, collectionId: String?) -> Unit,
    val navigateToRanking: () -> Unit,
    val navigateToCollection: (collectionId: String, collectionName: String) -> Unit,
)
