package com.mrsanglier.tsumegohero.data.model.user

import com.mrsanglier.tsumegohero.data.model.game.Rank

/** Ranking level on the bundled database: the study modes have no rank. */
data class Level(
    val rank: Rank,
)
