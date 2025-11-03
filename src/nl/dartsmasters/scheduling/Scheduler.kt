package nl.dartsmasters.scheduling

import nl.dartsmasters.domain.Match
import nl.dartsmasters.domain.Player

/**
 * Interface for tournament scheduling
 * Demonstrates abstraction for different tournament formats
 */
interface Scheduler {
    val name: String

    /**
     * Generate matches based on the list of players
     * Returns a list of matches scheduled according to the format
     */
    fun generateMatches(players: List<Player>, bestOf: Int = 5): List<Match>

    /**
     * Get description of the scheduling format
     */
    fun getDescription(): String

    /**
     * Calculate total number of matches for given players
     */
    fun calculateTotalMatches(playerCount: Int): Int
}
