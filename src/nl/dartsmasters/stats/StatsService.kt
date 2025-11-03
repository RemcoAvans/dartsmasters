package nl.dartsmasters.stats

import nl.dartsmasters.domain.Leg
import nl.dartsmasters.domain.Match
import nl.dartsmasters.domain.Player
import nl.dartsmasters.domain.Visit

/**
 * Service for calculating statistics
 * Demonstrates functional programming, higher-order functions, and pure functions
 * Object singleton pattern for stateless service
 */
object StatsService {

    /**
     * Calculate average score for a player across multiple legs
     * Pure function - no side effects
     */
    fun calculatePlayerAverage(legs: List<Leg>, playerId: Int): Double {
        val allVisits = legs
            .flatMap { it.visits }
            .filter { it.playerId == playerId }

        return if (allVisits.isEmpty()) 0.0
        else allVisits.map { it.totalScore }.average()
    }

    /**
     * Calculate highest checkout for a player
     * Demonstrates maxOfOrNull and nullable handling
     */
    fun calculateHighestCheckout(legs: List<Leg>, playerId: Int): Int {
        return legs
            .flatMap { it.visits }
            .filter { it.playerId == playerId }
            .maxOfOrNull { it.totalScore } ?: 0
    }

    /**
     * Calculate win rate for a player
     * Returns percentage as Double
     */
    fun calculateWinRate(matches: List<Match>, playerId: Int): Double {
        val playerMatches = matches.filter { match ->
            (match.player1.id == playerId || match.player2.id == playerId) && match.isFinished
        }

        if (playerMatches.isEmpty()) return 0.0

        val wins = playerMatches.count { it.winnerId == playerId }
        return (wins.toDouble() / playerMatches.size) * 100
    }

    /**
     * Get player statistics as a data class
     * Demonstrates working with data classes for returning complex data
     */
    data class PlayerStats(
        val player: Player,
        val matchesPlayed: Int,
        val matchesWon: Int,
        val legsWon: Int,
        val average: Double,
        val highestCheckout: Int,
        val winRate: Double
    ) {
        fun format(): String = """
            Player: ${player.getDisplayName()}
            Matches: $matchesPlayed (Won: $matchesWon, Win Rate: ${"%.1f".format(winRate)}%)
            Legs Won: $legsWon
            Average: ${"%.2f".format(average)}
            Highest Checkout: $highestCheckout
        """.trimIndent()
    }

    /**
     * Calculate comprehensive statistics for a player
     * Demonstrates function composition and complex data processing
     */
    fun calculatePlayerStats(player: Player, matches: List<Match>): PlayerStats {
        val playerMatches = matches.filter {
            it.player1.id == player.id || it.player2.id == player.id
        }

        val finishedMatches = playerMatches.filter { it.isFinished }
        val matchesWon = finishedMatches.count { it.winnerId == player.id }

        val allLegs = playerMatches.flatMap { it.legs }
        val legsWon = allLegs.count { it.winnerId == player.id }

        val average = calculatePlayerAverage(allLegs, player.id)
        val highestCheckout = calculateHighestCheckout(allLegs, player.id)
        val winRate = calculateWinRate(matches, player.id)

        return PlayerStats(
            player = player,
            matchesPlayed = finishedMatches.size,
            matchesWon = matchesWon,
            legsWon = legsWon,
            average = average,
            highestCheckout = highestCheckout,
            winRate = winRate
        )
    }

    /**
     * Filter players by minimum average
     * Higher-order function demonstrating predicate-based filtering
     */
    fun filterPlayersByAverage(
        players: List<Player>,
        matches: List<Match>,
        minAverage: Double
    ): List<Player> {
        return players.filter { player ->
            val legs = matches
                .filter { it.player1.id == player.id || it.player2.id == player.id }
                .flatMap { it.legs }
            calculatePlayerAverage(legs, player.id) >= minAverage
        }
    }

    /**
     * Generic filter function using predicate
     * Demonstrates generic higher-order function
     */
    fun <T> filterByPredicate(items: List<T>, predicate: (T) -> Boolean): List<T> {
        return items.filter(predicate)
    }

    /**
     * Get top N players by specific criteria
     * Demonstrates function type as parameter
     */
    fun getTopPlayers(
        players: List<Player>,
        matches: List<Match>,
        count: Int,
        sortBy: (PlayerStats) -> Double
    ): List<PlayerStats> {
        return players
            .map { calculatePlayerStats(it, matches) }
            .sortedByDescending(sortBy)
            .take(count)
    }

    /**
     * Calculate match statistics
     */
    data class MatchStats(
        val totalLegs: Int,
        val averageLegsPerMatch: Double,
        val longestMatch: Int,
        val shortestMatch: Int
    )

    /**
     * Analyze matches
     * Demonstrates working with collections and aggregations
     */
    fun analyzeMatches(matches: List<Match>): MatchStats {
        val finishedMatches = matches.filter { it.isFinished }

        if (finishedMatches.isEmpty()) {
            return MatchStats(0, 0.0, 0, 0)
        }

        val legCounts = finishedMatches.map { it.legs.size }

        return MatchStats(
            totalLegs = legCounts.sum(),
            averageLegsPerMatch = legCounts.average(),
            longestMatch = legCounts.maxOrNull() ?: 0,
            shortestMatch = legCounts.minOrNull() ?: 0
        )
    }

    /**
     * Extension function on List<Visit> for statistics
     * Demonstrates extension functions
     */
    fun List<Visit>.calculateTotalScore(): Int = sumOf { it.totalScore }

    /**
     * Calculate statistics with scope function
     * Demonstrates 'let' and 'run' usage
     */
    fun getFormattedStats(player: Player, matches: List<Match>): String {
        return calculatePlayerStats(player, matches).let { stats ->
            stats.format()
        }
    }
}
