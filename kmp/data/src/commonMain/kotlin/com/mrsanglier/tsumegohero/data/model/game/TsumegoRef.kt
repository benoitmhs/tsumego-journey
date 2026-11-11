package com.mrsanglier.tsumegohero.data.model.game

/** Identifies a problem whatever its origin: an id alone is ambiguous between the bundled database and user collections. */
data class TsumegoRef(
    val source: TsumegoSource,
    val id: String,
)
