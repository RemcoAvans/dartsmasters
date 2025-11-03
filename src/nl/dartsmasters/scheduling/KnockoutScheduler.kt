package nl.dartsmasters.scheduling

import nl.dartsmasters.domain.Match
import nl.dartsmasters.domain.Player
import kotlin.math.pow

/**
 * Knockout (single elimination) scheduler
 * Demonstrates different tournament format
 */
class KnockoutScheduler : Scheduler {
    override val name: String = "Knockout"

    /**
     * Generate first round of knockout matches
     * In a full implementation, subsequent rounds would be scheduled after matches complete
     */
    override fun generateMatches(players: List<Player>, bestOf: Int): List<Match> {
        require(players.size >= 2) { "Need at least 2 players for knockout" }
        require(isPowerOfTwo(players.size)) {
            "Knockout requires power of 2 players (2, 4, 8, 16, etc.). Got ${players.size}"
        }

        return players
            .chunked(2)  // Group players in pairs
            .map { pair ->
                Match.create(pair[0], pair[1], bestOf)
            }
    }

    /**
     * Generate next round from winners
     * Demonstrates working with nullable types and filtering
     */
    fun generateNextRound(previousMatches: List<Match>, bestOf: Int = 5): List<Match>? {
        // Check if all matches are finished
        if (previousMatches.any { !it.isFinished }) {
            return null  // Not all matches finished
        }

        // Get winners
        val winners = previousMatches.mapNotNull { it.getWinner() }

        if (winners.size < 2) {
            return null  // Tournament finished
        }

        // Generate next round
        return winners
            .chunked(2)
            .mapNotNull { pair ->
                if (pair.size == 2) Match.create(pair[0], pair[1], bestOf)
                else null
            }
    }

    override fun calculateTotalMatches(playerCount: Int): Int {
        require(playerCount >= 2) { "Need at least 2 players" }
        require(isPowerOfTwo(playerCount)) { "Knockout requires power of 2 players" }

        // Formula: n - 1 (where n is number of players)
        return playerCount - 1
    }

    override fun getDescription(): String {
        return "Knockout - Single elimination. Requires power of 2 players."
    }

    /**
     * Check if number is power of 2
     * Demonstrates extension-like utility method
     */
    private fun isPowerOfTwo(n: Int): Boolean {
        if (n <= 0) return false
        return (n and (n - 1)) == 0
    }

    /**
     * Calculate number of rounds
     * Demonstrates mathematical operations
     */
    fun calculateRounds(playerCount: Int): Int {
        require(isPowerOfTwo(playerCount)) { "Must be power of 2" }
        return kotlin.math.log2(playerCount.toDouble()).toInt()
    }
}
