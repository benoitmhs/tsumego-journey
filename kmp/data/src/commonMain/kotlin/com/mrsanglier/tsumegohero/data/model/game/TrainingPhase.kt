package com.mrsanglier.tsumegohero.data.model.game

/** Which study flow an attempt was played in. */
enum class TrainingPhase {
    /** Double success repetition on a user collection. */
    Precision,

    /** Deep reading on a user collection, without repetition. */
    Depth,

    /** Spaced repetition review of a reflex problem. */
    Review,

    /** First study of a reflex problem before it joins the review pile. */
    Learning,
}
