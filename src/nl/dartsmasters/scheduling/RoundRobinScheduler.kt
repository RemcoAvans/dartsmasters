package nl.dartsmasters.scheduling

import nl.dartsmasters.domain.Match
import nl.dartsmasters.domain.Player

/**
 * Round-robin scheduler - every player plays every other player once
 * Demonstrates functional programming with combinations
 */
class RoundRobinScheduler : Scheduler {
    override val name: String = "Round Robin"

    /**
     * Generate round-robin matches
     * Demonstrates nested loops, functional operations, and collections
     */
    override fun generateMatches(players: List<Player>, bestOf: Int): List<Match> {
        require(players.size >= 2) { "Need at least 2 players for round robin" }

        val matches = mutableListOf<Match>()

        // Generate all combinations (each pair plays once)
        for (i in players.indices) {
            for (j in i + 1 until players.size) {
                matches.add(Match.create(players[i], players[j], bestOf))
            }
        }

        return matches
    }

    /**
     * Alternative functional approach using flatMap and filter
     * Demonstrates higher-order functions and lambda expressions
     */
    fun generateMatchesFunctional(players: List<Player>, bestOf: Int = 5): List<Match> {
        require(players.size >= 2) { "Need at least 2 players for round robin" }

        return players.flatMapIndexed { index, player1 ->
            players.drop(index + 1).map { player2 ->
                Match.create(player1, player2, bestOf)
            }
        }
    }

    override fun calculateTotalMatches(playerCount: Int): Int {
        // Formula: n * (n - 1) / 2
        require(playerCount >= 2) { "Need at least 2 players" }
        return (playerCount * (playerCount - 1)) / 2
    }

    override fun getDescription(): String {
        return "Round Robin - Each player faces every other player once"
    }
}
