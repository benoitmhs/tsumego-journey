package com.mrsanglier.tsumegohero.data.model.game

import kotlin.time.Instant

/** Attempts history of one problem of the bundled database. */
data class LibraryAttemptStat(
    val tsumegoId: String,
    val succeeded: Boolean,
    val lastAttemptDate: Instant,
)
