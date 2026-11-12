package com.mrsanglier.tsumegohero.data.model.collection

import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import kotlin.time.Instant

/**
 * @property trainingMode mode the collection is studied in, null when not studied
 * @property studyStartedAt when the mode was attributed: orders the collections of a mode
 */
data class TsumegoCollection(
    val id: String,
    val name: String,
    val createdAt: Instant,
    val trainingMode: TrainingMode? = null,
    val studyStartedAt: Instant? = null,
)
