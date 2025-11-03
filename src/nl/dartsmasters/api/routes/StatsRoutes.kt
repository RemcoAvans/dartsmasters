package nl.dartsmasters.api.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import nl.dartsmasters.api.dto.ApiResponse
import nl.dartsmasters.api.dto.ErrorResponse
import nl.dartsmasters.api.mappers.toDTO
import nl.dartsmasters.api.services.MatchService
import nl.dartsmasters.api.services.PlayerService
import nl.dartsmasters.stats.StatsService

/**
 * REST API routes for Statistics
 * Demonstrates functional programming concepts in API context
 */
fun Route.statsRoutes(playerService: PlayerService, matchService: MatchService) {

    route("/stats") {

        // GET /api/stats/player/{id} - Get player statistics
        get("/player/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("INVALID_ID", "Invalid player ID")
                )
                return@get
            }

            val player = playerService.getPlayerById(id)
            if (player == null) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ErrorResponse("NOT_FOUND", "Player not found")
                )
                return@get
            }

            val allMatches = matchService.getAllMatches()
            val stats = StatsService.calculatePlayerStats(player, allMatches)

            call.respond(
                ApiResponse(
                    success = true,
                    data = stats.toDTO()
                )
            )
        }

        // GET /api/stats/players - Get all player statistics
        get("/players") {
            val allPlayers = playerService.getAllPlayers()
            val allMatches = matchService.getAllMatches()

            val stats = allPlayers.map { player ->
                StatsService.calculatePlayerStats(player, allMatches).toDTO()
            }

            call.respond(
                ApiResponse(
                    success = true,
                    data = stats
                )
            )
        }

        // GET /api/stats/top?count=5&sortBy=average - Get top players
        get("/top") {
            val count = call.request.queryParameters["count"]?.toIntOrNull() ?: 10
            val sortBy = call.request.queryParameters["sortBy"] ?: "winRate"

            val allPlayers = playerService.getAllPlayers()
            val allMatches = matchService.getAllMatches()

            val sortFunction: (StatsService.PlayerStats) -> Double = when (sortBy) {
                "average" -> { stats -> stats.average }
                "winRate" -> { stats -> stats.winRate }
                "matchesWon" -> { stats -> stats.matchesWon.toDouble() }
                "highestCheckout" -> { stats -> stats.highestCheckout.toDouble() }
                else -> { stats -> stats.winRate }
            }

            val topPlayers = StatsService.getTopPlayers(
                allPlayers,
                allMatches,
                count,
                sortFunction
            )

            call.respond(
                ApiResponse(
                    success = true,
                    data = topPlayers.map { it.toDTO() }
                )
            )
        }

        // GET /api/stats/matches - Get match statistics
        get("/matches") {
            val allMatches = matchService.getAllMatches()
            val matchStats = StatsService.analyzeMatches(allMatches)

            @kotlinx.serialization.Serializable
            data class MatchStatsDTO(
                val totalMatches: Int,
                val finishedMatches: Int,
                val totalLegs: Int,
                val averageLegsPerMatch: Double,
                val longestMatch: Int,
                val shortestMatch: Int
            )

            val dto = MatchStatsDTO(
                totalMatches = allMatches.size,
                finishedMatches = allMatches.count { it.isFinished },
                totalLegs = matchStats.totalLegs,
                averageLegsPerMatch = matchStats.averageLegsPerMatch,
                longestMatch = matchStats.longestMatch,
                shortestMatch = matchStats.shortestMatch
            )

            call.respond(
                ApiResponse(
                    success = true,
                    data = dto
                )
            )
        }

        // GET /api/stats/leaderboard - Get complete leaderboard
        get("/leaderboard") {
            val allPlayers = playerService.getAllPlayers()
            val allMatches = matchService.getAllMatches()

            val leaderboard = allPlayers
                .map { player -> StatsService.calculatePlayerStats(player, allMatches) }
                .sortedByDescending { it.winRate }
                .map { it.toDTO() }

            call.respond(
                ApiResponse(
                    success = true,
                    data = leaderboard
                )
            )
        }
    }
}
