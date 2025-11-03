package nl.dartsmasters.tournament

import nl.dartsmasters.domain.Match
import nl.dartsmasters.domain.Player
import nl.dartsmasters.rules.Rules
import nl.dartsmasters.scheduling.Scheduler

/**
 * Tournament class that brings everything together
 * Demonstrates composition, encapsulation, and complex object management
 */
class Tournament(
    val name: String,
    val rules: Rules,
    val scheduler: Scheduler,
    private val players: MutableList<Player> = mutableListOf()
) {
    private val _matches = mutableListOf<Match>()
    val matches: List<Match> get() = _matches.toList()

    val isScheduled: Boolean
        get() = _matches.isNotEmpty()

    /**
     * Add player to tournament
     * Demonstrates validation and encapsulation
     */
    fun addPlayer(player: Player) {
        if (isScheduled) {
            throw IllegalStateException("Cannot add players after tournament is scheduled")
        }
        if (players.any { it.id == player.id }) {
            throw IllegalArgumentException("Player ${player.name} already in tournament")
        }
        players.add(player)
    }

    /**
     * Add multiple players at once
     * Demonstrates vararg and forEach
     */
    fun addPlayers(vararg newPlayers: Player) {
        newPlayers.forEach { addPlayer(it) }
    }

    /**
     * Generate match schedule
     * Demonstrates scope function 'also'
     */
    fun scheduleMatches(bestOf: Int = 5) {
        require(players.size >= 2) { "Need at least 2 players to schedule matches" }

        _matches.clear()
        _matches.addAll(scheduler.generateMatches(players, bestOf))
    }

    /**
     * Get players list
     */
    fun getPlayers(): List<Player> = players.toList()

    /**
     * Get standings sorted by wins
     * Demonstrates functional operations: map, groupBy, sortedByDescending
     */
    fun getStandings(): List<Pair<Player, Int>> {
        val wins = mutableMapOf<Int, Int>()

        // Count wins for each player
        players.forEach { player ->
            wins[player.id] = _matches.count { match ->
                match.isFinished && match.winnerId == player.id
            }
        }

        // Return sorted list
        return players
            .map { player -> player to (wins[player.id] ?: 0) }
            .sortedByDescending { it.second }
    }

    /**
     * Get match by ID
     * Demonstrates find operation and nullable return
     */
    fun getMatchById(id: Int): Match? = _matches.find { it.id == id }

    /**
     * Get matches for specific player
     * Demonstrates filtering
     */
    fun getMatchesForPlayer(playerId: Int): List<Match> {
        return _matches.filter {
            it.player1.id == playerId || it.player2.id == playerId
        }
    }

    /**
     * Get finished matches
     */
    fun getFinishedMatches(): List<Match> = _matches.filter { it.isFinished }

    /**
     * Get pending matches
     */
    fun getPendingMatches(): List<Match> = _matches.filter { !it.isFinished }

    /**
     * Check if tournament is complete
     */
    fun isComplete(): Boolean = isScheduled && _matches.all { it.isFinished }

    /**
     * Get tournament summary
     * Demonstrates multiline string with template expressions
     */
    fun getSummary(): String = """
        Tournament: $name
        Rules: ${rules.name}
        Format: ${scheduler.name}
        Players: ${players.size}
        Matches: ${_matches.size} (${getFinishedMatches().size} finished, ${getPendingMatches().size} pending)
        Complete: ${isComplete()}
    """.trimIndent()

    /**
     * Builder-style configuration using lambda with receiver
     * Demonstrates DSL-like syntax
     */
    companion object {
        fun build(
            name: String,
            rules: Rules,
            scheduler: Scheduler,
            init: Tournament.() -> Unit
        ): Tournament {
            return Tournament(name, rules, scheduler).apply(init)
        }
    }

    /**
     * Apply configuration with scope function
     * Demonstrates 'apply' for fluent configuration
     */
    fun configure(block: Tournament.() -> Unit): Tournament = apply(block)
}

/**
 * Extension function for Tournament
 * Demonstrates extension functions
 */
fun Tournament.printStandings() {
    println("\n=== Standings for $name ===")
    getStandings().forEachIndexed { index, (player, wins) ->
        println("${index + 1}. ${player.getDisplayName()} - $wins wins")
    }
}
