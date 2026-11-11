package com.mrsanglier.tsumegohero.data.model.game

/** Which training flow an attempt was played in. */
enum class TrainingPhase {
    /** Rank based training on the bundled database: the only phase that counts for the level and the problem streak. */
    Standard,

    /** Double success repetition on a user collection. */
    Precision,

    /** Deep reading on a user collection, without repetition. */
    Depth,

    /** Spaced repetition review of a reflex problem. */
    Review,

    /** First study of a reflex problem before it joins the review pile. */
    Learning,
}
