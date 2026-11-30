package com.jesper.dgscorekeeper.round

import java.io.Serializable

const val MIN_SCORE = 1
internal const val MAX_PLAYERS = 4
private const val DEFAULT_SCORE = 3

data class HoleInfo(val lengthMeters: Int?, val par: Int?, val number: Int) : Serializable

data class CourseLayout(val name: String, val holes: List<HoleInfo>) : Serializable

data class CourseInfo(val name: String, val layouts: List<CourseLayout>) : Serializable

data class Round(
    val course: CourseInfo,
    val layout: CourseLayout,
    val playerCount: Int = 1,
    val playerScores: List<List<Int>> = List(MAX_PLAYERS) { List(layout.holes.size) { DEFAULT_SCORE } },
) {
    val totals: List<Int> get() = playerScores.take(playerCount).map { it.sum() }

    fun scoresForHole(hole: Int): List<Int> = playerScores.take(playerCount).map { it[hole] }

    fun withPlayerCount(count: Int): Round = copy(playerCount = count.coerceIn(1, MAX_PLAYERS))

    fun changeScore(player: Int, hole: Int, amount: Int): Round {
        if (player !in 0 until playerCount || hole !in layout.holes.indices) return this

        val scores = playerScores.toMutableList()
        val holes = scores[player].toMutableList()
        holes[hole] = (holes[hole] + amount).coerceAtLeast(MIN_SCORE)
        scores[player] = holes
        return copy(playerScores = scores)
    }
}
