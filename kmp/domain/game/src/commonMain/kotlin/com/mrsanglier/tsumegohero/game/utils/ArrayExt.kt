package com.mrsanglier.tsumegohero.game.utils

import com.mrsanglier.tsumegohero.game.model.Board
import com.mrsanglier.tsumegohero.game.model.Grid
import com.mrsanglier.tsumegohero.game.model.Stone
import kotlin.random.Random

internal fun Grid.zobristHash(boardSize: Int): Long {
    var hash = 0L
    for (y in 0 until boardSize) {
        for (x in 0 until boardSize) {
            when (this[y][x]) {
                Stone.BLACK -> hash = hash xor ArrayExt.zobristTable[y][x][0]
                Stone.WHITE -> hash = hash xor ArrayExt.zobristTable[y][x][1]
                null -> {}
            }
        }
    }
    return hash
}

private object ArrayExt {
    private val rng = Random(0xCAFEBABEL)
    val zobristTable: Array<Array<LongArray>> = Array(Board.MAX_SIZE) {
        Array(Board.MAX_SIZE) {
            LongArray(2) { rng.nextLong() }
        }
    }
}

internal fun Grid.copy(): Grid {
    val yLength = this.size
    val xLength = this.firstOrNull()?.size ?: 0
    val newGrid: Grid = Array(yLength) {
        Array(xLength) { null }
    }
    for (y in 0 until yLength)
        for (x in 0 until xLength)
            newGrid[y][x] = this[y][x]

    return newGrid
}