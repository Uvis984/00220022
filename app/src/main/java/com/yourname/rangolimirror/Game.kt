package com.yourname.rangolimirror

import kotlin.random.Random

const val N = 8

data class Level(val symmetry: Int, val target: List<Int>, val par: Int)

/** All cells that change together when (row, col) is tapped. */
fun mirrors(row: Int, col: Int, symmetry: Int): Set<Int> {
    val m = N - 1
    val points = mutableListOf(row to col, row to m - col, m - row to col, m - row to m - col)
    if (symmetry == 8) points += points.map { (r, c) -> c to r }
    return points.map { (r, c) -> r * N + c }.toSet()
}

/** Tapping with the same color erases; any other color repaints. 0 means empty. */
fun paint(board: List<Int>, row: Int, col: Int, color: Int, symmetry: Int): List<Int> {
    val value = if (board[row * N + col] == color) 0 else color
    val cells = mirrors(row, col, symmetry)
    return board.mapIndexed { i, old -> if (i in cells) value else old }
}

/** The same level number always gives the same puzzle. */
fun makeLevel(number: Int): Level {
    val random = Random(number)
    val symmetry = if (number <= 5) 4 else 8
    val spots = (0 until N / 2).flatMap { r -> (0 until N / 2).map { c -> r to c } }
        .filter { (r, c) -> symmetry == 4 || r <= c }
        .shuffled(random)
        .take(minOf(2 + number / 2, 9))
    var target = List(N * N) { 0 }
    for ((r, c) in spots) target = paint(target, r, c, random.nextInt(1, 4), symmetry)
    return Level(symmetry, target, spots.size)
}
