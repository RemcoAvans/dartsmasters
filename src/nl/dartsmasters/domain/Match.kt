package nl.dartsmasters.domain

import nl.dartsmasters.repository.HasId

/**
 * Represents a match between two players
 * Demonstrates encapsulation and polymorphism preparation
 */
data class Match(
    override val id: Int,
    val player1: Player,
    val player2: Player,
    val bestOf: Int = 5  // Best of 5 legs by default
) : HasId {
    private val _legs = mutableListOf<Leg>()
    val legs: List<Leg> get() = _legs.toList()

    var winnerId: Int? = null
        private set

    val isFinished: Boolean
        get() = winnerId != null

    /**
     * Add a completed leg to this match
     */
    fun addLeg(leg: Leg) {
        if (isFinished) {
            throw IllegalStateException("Cannot add leg to finished match")
        }

        if (!leg.isFinished) {
            throw IllegalArgumentException("Can only add finished legs to match")
        }

        _legs.add(leg)
        checkMatchWinner()
    }

    /**
     * Check if match is won
     * Uses functional approach with count
     */
    private fun checkMatchWinner() {
        val legsToWin = (bestOf / 2) + 1

        val player1Wins = _legs.count { it.winnerId == player1.id }
        val player2Wins = _legs.count { it.winnerId == player2.id }

        when {
            player1Wins >= legsToWin -> winnerId = player1.id
            player2Wins >= legsToWin -> winnerId = player2.id
        }
    }

    /**
     * Get current score
     */
    fun getScore(): Pair<Int, Int> {
        val player1Wins = _legs.count { it.winnerId == player1.id }
        val player2Wins = _legs.count { it.winnerId == player2.id }
        return Pair(player1Wins, player2Wins)
    }

    /**
     * Get winner
     * Demonstrates Elvis operator and nullable types
     */
    fun getWinner(): Player? = when (winnerId) {
        player1.id -> player1
        player2.id -> player2
        else -> null
    }

    // Companion object for ID generation
    companion object {
        private var nextId = 1

        fun create(player1: Player, player2: Player, bestOf: Int = 5): Match {
            return Match(nextId++, player1, player2, bestOf)
        }
    }
}
