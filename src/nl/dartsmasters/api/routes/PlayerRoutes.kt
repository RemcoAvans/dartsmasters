package nl.dartsmasters.api.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import nl.dartsmasters.api.dto.ApiResponse
import nl.dartsmasters.api.dto.CreatePlayerRequest
import nl.dartsmasters.api.dto.ErrorResponse
import nl.dartsmasters.api.mappers.toDTO
import nl.dartsmasters.api.services.PlayerService

/**
 * REST API routes for Player management
 * Demonstrates Ktor routing and RESTful API design
 */
fun Route.playerRoutes(playerService: PlayerService) {

    route("/players") {

        // GET /api/players - Get all players
        get {
            val players = playerService.getAllPlayers()
            call.respond(
                ApiResponse(
                    success = true,
                    data = players.map { it.toDTO() }
                )
            )
        }

        // GET /api/players/{id} - Get player by ID
        get("/{id}") {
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

            call.respond(
                ApiResponse(
                    success = true,
                    data = player.toDTO()
                )
            )
        }

        // POST /api/players - Create new player
        post {
            try {
                val request = call.receive<CreatePlayerRequest>()

                if (request.name.isBlank()) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse("INVALID_NAME", "Player name cannot be empty")
                    )
                    return@post
                }

                val player = playerService.createPlayer(request.name, request.nickname)
                call.respond(
                    HttpStatusCode.Created,
                    ApiResponse(
                        success = true,
                        data = player.toDTO(),
                        message = "Player created successfully"
                    )
                )
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("CREATE_FAILED", e.message ?: "Failed to create player")
                )
            }
        }

        // PUT /api/players/{id} - Update player
        put("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("INVALID_ID", "Invalid player ID")
                )
                return@put
            }

            try {
                val request = call.receive<CreatePlayerRequest>()
                val updated = playerService.updatePlayer(id, request.name, request.nickname)

                if (updated == null) {
                    call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse("NOT_FOUND", "Player not found")
                    )
                    return@put
                }

                call.respond(
                    ApiResponse(
                        success = true,
                        data = updated.toDTO(),
                        message = "Player updated successfully"
                    )
                )
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("UPDATE_FAILED", e.message ?: "Failed to update player")
                )
            }
        }

        // DELETE /api/players/{id} - Delete player
        delete("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("INVALID_ID", "Invalid player ID")
                )
                return@delete
            }

            val deleted = playerService.deletePlayer(id)
            if (!deleted) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ErrorResponse("NOT_FOUND", "Player not found")
                )
                return@delete
            }

            call.respond(
                ApiResponse(
                    success = true,
                    message = "Player deleted successfully"
                )
            )
        }

        // GET /api/players/search?name=xxx - Search players by name
        get("/search") {
            val name = call.request.queryParameters["name"]
            if (name.isNullOrBlank()) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("INVALID_QUERY", "Name parameter is required")
                )
                return@get
            }

            val players = playerService.findPlayersByName(name)
            call.respond(
                ApiResponse(
                    success = true,
                    data = players.map { it.toDTO() }
                )
            )
        }
    }
}
