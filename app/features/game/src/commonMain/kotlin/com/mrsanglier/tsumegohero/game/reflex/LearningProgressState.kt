package com.mrsanglier.tsumegohero.game.reflex

import androidx.compose.runtime.Immutable

/** Learning progress of a reviewed problem, from [previous] to [current] (between 0 and 1). */
@Immutable
internal data class LearningProgressState(
    val previous: Float,
    val current: Float,
    val isLearned: Boolean,
    val isLeech: Boolean,
)
