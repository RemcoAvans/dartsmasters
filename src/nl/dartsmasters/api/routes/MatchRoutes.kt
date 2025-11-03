package nl.dartsmasters.api.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import nl.dartsmasters.api.dto.*
import nl.dartsmasters.api.mappers.toDTO
import nl.dartsmasters.api.services.MatchService
import nl.dartsmasters.domain.Leg
import nl.dartsmasters.domain.Visit

/**
 * REST API routes for Match management
 */
fun Route.matchRoutes(matchService: MatchService) {

    route("/matches") {

        // GET /api/matches - Get all matches
        get {
            val matches = matchService.getAllMatches()
            call.respond(
                ApiResponse(
                    success = true,
                    data = matches.map { it.toDTO() }
                )
            )
        }

        // GET /api/matches/{id} - Get match by ID
        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("INVALID_ID", "Invalid match ID")
                )
                return@get
            }

            val match = matchService.getMatchById(id)
            if (match == null) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ErrorResponse("NOT_FOUND", "Match not found")
                )
                return@get
            }

            call.respond(
                ApiResponse(
                    success = true,
                    data = match.toDTO()
                )
            )
        }

        // POST /api/matches - Create new match
        post {
            try {
                @kotlinx.serialization.Serializable
                data class CreateMatchRequest(
                    val player1Id: Int,
                    val player2Id: Int,
                    val bestOf: Int = 5
                )

                val request = call.receive<CreateMatchRequest>()

                if (request.bestOf <= 0 || request.bestOf % 2 == 0) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse("INVALID_BEST_OF", "BestOf must be positive and odd")
                    )
                    return@post
                }

                val match = matchService.createMatch(
                    request.player1Id,
                    request.player2Id,
                    request.bestOf
                )

                if (match == null) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse("CREATE_FAILED", "Failed to create match - check player IDs")
                    )
                    return@post
                }

                call.respond(
                    HttpStatusCode.Created,
                    ApiResponse(
                        success = true,
                        data = match.toDTO(),
                        message = "Match created successfully"
                    )
                )
            } catch (e: IllegalArgumentException) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("INVALID_REQUEST", e.message ?: "Invalid request")
                )
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    ErrorResponse("CREATE_FAILED", e.message ?: "Failed to create match")
                )
            }
        }

        // POST /api/matches/{id}/legs/{legId}/visits - Add visit to leg
        post("/{matchId}/legs/{legId}/visits") {
            val matchId = call.parameters["matchId"]?.toIntOrNull()
            val legId = call.parameters["legId"]?.toIntOrNull()

            if (matchId == null || legId == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("INVALID_ID", "Invalid match or leg ID")
                )
                return@post
            }

            try {
                val request = call.receive<AddVisitRequest>()
                val match = matchService.getMatchById(matchId)

                if (match == null) {
                    call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse("NOT_FOUND", "Match not found")
                    )
                    return@post
                }

                // Find the leg and add visit
                val leg = match.legs.getOrNull(legId)
                if (leg == null) {
                    call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse("NOT_FOUND", "Leg not found")
                    )
                    return@post
                }

                val visit = Visit(request.dart1, request.dart2, request.dart3, request.playerId)
                leg.addVisit(visit)

                call.respond(
                    ApiResponse(
                        success = true,
                        data = match.toDTO(),
                        message = "Visit added successfully"
                    )
                )
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("ADD_VISIT_FAILED", e.message ?: "Failed to add visit")
                )
            }
        }

        // GET /api/matches/finished - Get finished matches
        get("/finished") {
            val matches = matchService.getFinishedMatches()
            call.respond(
                ApiResponse(
                    success = true,
                    data = matches.map { it.toDTO() }
                )
            )
        }

        // GET /api/matches/pending - Get pending matches
        get("/pending") {
            val matches = matchService.getPendingMatches()
            call.respond(
                ApiResponse(
                    success = true,
                    data = matches.map { it.toDTO() }
                )
            )
        }

        // GET /api/matches/player/{playerId} - Get matches for specific player
        get("/player/{playerId}") {
            val playerId = call.parameters["playerId"]?.toIntOrNull()
            if (playerId == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("INVALID_ID", "Invalid player ID")
                )
                return@get
            }

            val matches = matchService.getMatchesForPlayer(playerId)
            call.respond(
                ApiResponse(
                    success = true,
                    data = matches.map { it.toDTO() }
                )
            )
        }
    }
}
