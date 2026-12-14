package com.mrsanglier.tsumegohero.game.model

import com.mrsanglier.tsumegohero.game.utils.copy

typealias Grid = Array<Array<Stone?>>

class Board(
    val boardSize: Int = DEFAULT_SIZE,
    val grid: Grid =
        Array(boardSize) {
            Array(boardSize) { null }
        },
    val moveIndex: Int = 0,
    val previousHash: Long? = null,
    val capturedStone: Map<Int, Set<Cell>> = mapOf(),
) {

    val blackStones: Set<Cell>
        get() = grid.flatMapIndexed { y, row ->
            row.mapIndexedNotNull { x, stone ->
                Cell(x, y).takeIf {
                    stone == Stone.BLACK
                }
            }
        }.toSet()

    val whiteStones: Set<Cell>
        get() = grid.flatMapIndexed { y, row ->
            row.mapIndexedNotNull { x, stone ->
                Cell(x, y).takeIf {
                    stone == Stone.WHITE
                }
            }
        }.toSet()

    fun copy(
        previousHash: Long? = this.previousHash,
        moveIndex: Int = this.moveIndex,
        capturedStone: Map<Int, Set<Cell>> = this.capturedStone,
        grid: Grid = this.grid.copy(),
    ): Board = Board(
        boardSize = boardSize,
        grid = grid,
        previousHash = previousHash,
        moveIndex = moveIndex,
        capturedStone = capturedStone,
    )

    fun getStoneAt(cell: Cell): Stone? =
        if (onBoard(cell)) grid[cell.y][cell.x] else null

    fun setupStone(cell: Cell, stone: Stone) {
        if (cell.x in 0 until boardSize && cell.y in 0 until boardSize)
            grid[cell.y][cell.x] = stone
    }

    fun onBoard(cell: Cell): Boolean =
        cell.x in 0 until boardSize && cell.y in 0 until boardSize

    companion object {
        const val DEFAULT_SIZE: Int = 19

        /** SGF coordinates are single lowercase letters (a..z). */
        const val MAX_SIZE: Int = 26

        /** Odd sizes only: the board needs a center line (tengen, side hoshi). */
        fun isValidSize(size: Int): Boolean = size in 1..MAX_SIZE && size % 2 == 1
    }
}