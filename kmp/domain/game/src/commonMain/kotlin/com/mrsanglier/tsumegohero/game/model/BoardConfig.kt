package com.mrsanglier.tsumegohero.game.model

/**
 * @property transpose true swaps the x and y coordinates of the problem (mirror along the main diagonal),
 * applied before [rotation]
 */
data class BoardConfig(
    val rotation: Rotation,
    val changeColor: Boolean,
    val transpose: Boolean = false,
) {
    companion object {
        /** The board as written in the SGF. */
        val None: BoardConfig = BoardConfig(rotation = Rotation.None, changeColor = false)

        fun random(): BoardConfig = BoardConfig(
            rotation = Rotation.entries.random(),
            changeColor = setOf(true, false).random(),
            transpose = setOf(true, false).random(),
        )
    }
}

enum class Rotation {
    `90`, `180`, `-90`, None;
}