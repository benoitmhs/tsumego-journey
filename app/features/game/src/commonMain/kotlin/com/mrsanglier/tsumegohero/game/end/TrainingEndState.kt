package com.mrsanglier.tsumegohero.game.end

import androidx.compose.runtime.Immutable
import com.mrsanglier.tsumegohero.coreui.componants.button.THButtonState
import com.mrsanglier.tsumegohero.coreui.componants.icon.IconSpec
import com.mrsanglier.tsumegohero.coreui.componants.text.TextSpec

/** End of a training session (collection finished, nothing left today, end of review…). */
@Immutable
data class TrainingEndState(
    val icon: IconSpec,
    val title: TextSpec,
    val message: TextSpec,
    val buttons: List<THButtonState>,
)
