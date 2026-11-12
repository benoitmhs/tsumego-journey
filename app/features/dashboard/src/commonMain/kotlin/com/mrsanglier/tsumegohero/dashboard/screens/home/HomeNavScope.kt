package com.mrsanglier.tsumegohero.dashboard.screens.home

import com.mrsanglier.tsumegohero.data.model.game.TrainingMode

data class HomeNavScope(
    val navigateToTraining: (trainingMode: TrainingMode) -> Unit,
    val navigateToRanking: () -> Unit,
)
