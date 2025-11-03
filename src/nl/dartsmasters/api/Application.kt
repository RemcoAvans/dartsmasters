package nl.dartsmasters.api

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import nl.dartsmasters.api.dto.ErrorResponse
import nl.dartsmasters.api.routes.matchRoutes
import nl.dartsmasters.api.routes.playerRoutes
import nl.dartsmasters.api.routes.statsRoutes
import nl.dartsmasters.api.services.MatchService
import nl.dartsmasters.api.services.PlayerService

/**
 * Main Ktor application entry point
 * Demonstrates Ktor server setup and configuration
 */
fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // Initialize services
    val playerService = PlayerService()
    val matchService = MatchService(playerService)

    // Configure serialization
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
        })
    }

    // Configure CORS
    install(CORS) {
        anyHost()
        allowHeader(HttpHeaders.ContentType)
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
    }

    // Configure status pages (error handling)
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse(
                    error = "INTERNAL_ERROR",
                    message = cause.message ?: "An unexpected error occurred"
                )
            )
        }
    }

    // Configure routing
    routing {
        // Root endpoint
        get("/") {
            call.respondText(
                """
                {
                  "name": "DartsMaster API",
                  "version": "1.0.0",
                  "description": "REST API for Darts Tournament Management",
                  "endpoints": {
                    "players": "/api/players",
                    "matches": "/api/matches",
                    "stats": "/api/stats",
                    "documentation": "/api/docs"
                  }
                }
                """.trimIndent(),
                ContentType.Application.Json
            )
        }

        // Health check
        get("/health") {
            call.respond(
                mapOf(
                    "status" to "UP",
                    "service" to "DartsMaster API",
                    "timestamp" to System.currentTimeMillis()
                )
            )
        }

        // API routes
        route("/api") {
            playerRoutes(playerService)
            matchRoutes(matchService)
            statsRoutes(playerService, matchService)

            // API documentation endpoint
            get("/docs") {
                call.respondText(getApiDocumentation(), ContentType.Text.Html)
            }
        }
    }

    // Log startup
    environment.log.info("DartsMaster API started on http://localhost:8080")
}

/**
 * Generate API documentation HTML
 */
fun getApiDocumentation(): String {
    return """
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DartsMaster API Documentation</title>
    <style>
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            max-width: 1200px;
            margin: 0 auto;
            padding: 20px;
            background: #f5f5f5;
        }
        h1 { color: #2c3e50; border-bottom: 3px solid #3498db; padding-bottom: 10px; }
        h2 { color: #34495e; margin-top: 30px; }
        .endpoint {
            background: white;
            padding: 15px;
            margin: 10px 0;
            border-radius: 5px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
        }
        .method {
            display: inline-block;
            padding: 5px 10px;
            border-radius: 3px;
            color: white;
            font-weight: bold;
            margin-right: 10px;
        }
        .get { background: #3498db; }
        .post { background: #2ecc71; }
        .put { background: #f39c12; }
        .delete { background: #e74c3c; }
        .path { color: #7f8c8d; font-family: monospace; }
        .description { margin-top: 10px; color: #555; }
        code {
            background: #ecf0f1;
            padding: 2px 6px;
            border-radius: 3px;
            font-family: 'Courier New', monospace;
        }
        pre {
            background: #2c3e50;
            color: #ecf0f1;
            padding: 15px;
            border-radius: 5px;
            overflow-x: auto;
        }
    </style>
</head>
<body>
    <h1>🎯 DartsMaster API Documentation</h1>
    <p>REST API for managing darts tournaments, players, matches, and statistics.</p>
    <p><strong>Base URL:</strong> <code>http://localhost:8080/api</code></p>

    <h2>🎮 Player Endpoints</h2>

    <div class="endpoint">
        <span class="method get">GET</span>
        <span class="path">/api/players</span>
        <div class="description">Get all players</div>
    </div>

    <div class="endpoint">
        <span class="method get">GET</span>
        <span class="path">/api/players/{id}</span>
        <div class="description">Get player by ID</div>
    </div>

    <div class="endpoint">
        <span class="method post">POST</span>
        <span class="path">/api/players</span>
        <div class="description">Create new player</div>
        <pre>{ "name": "John Doe", "nickname": "The Champion" }</pre>
    </div>

    <div class="endpoint">
        <span class="method put">PUT</span>
        <span class="path">/api/players/{id}</span>
        <div class="description">Update player</div>
        <pre>{ "name": "John Doe Updated", "nickname": "New Nickname" }</pre>
    </div>

    <div class="endpoint">
        <span class="method delete">DELETE</span>
        <span class="path">/api/players/{id}</span>
        <div class="description">Delete player</div>
    </div>

    <div class="endpoint">
        <span class="method get">GET</span>
        <span class="path">/api/players/search?name={query}</span>
        <div class="description">Search players by name</div>
    </div>

    <h2>🎲 Match Endpoints</h2>

    <div class="endpoint">
        <span class="method get">GET</span>
        <span class="path">/api/matches</span>
        <div class="description">Get all matches</div>
    </div>

    <div class="endpoint">
        <span class="method get">GET</span>
        <span class="path">/api/matches/{id}</span>
        <div class="description">Get match by ID</div>
    </div>

    <div class="endpoint">
        <span class="method post">POST</span>
        <span class="path">/api/matches</span>
        <div class="description">Create new match</div>
        <pre>{ "player1Id": 1, "player2Id": 2, "bestOf": 5 }</pre>
    </div>

    <div class="endpoint">
        <span class="method get">GET</span>
        <span class="path">/api/matches/finished</span>
        <div class="description">Get all finished matches</div>
    </div>

    <div class="endpoint">
        <span class="method get">GET</span>
        <span class="path">/api/matches/pending</span>
        <div class="description">Get all pending matches</div>
    </div>

    <div class="endpoint">
        <span class="method get">GET</span>
        <span class="path">/api/matches/player/{playerId}</span>
        <div class="description">Get all matches for a specific player</div>
    </div>

    <h2>📊 Statistics Endpoints</h2>

    <div class="endpoint">
        <span class="method get">GET</span>
        <span class="path">/api/stats/player/{id}</span>
        <div class="description">Get statistics for a specific player</div>
    </div>

    <div class="endpoint">
        <span class="method get">GET</span>
        <span class="path">/api/stats/players</span>
        <div class="description">Get statistics for all players</div>
    </div>

    <div class="endpoint">
        <span class="method get">GET</span>
        <span class="path">/api/stats/top?count={n}&sortBy={field}</span>
        <div class="description">
            Get top N players. Sort by: <code>average</code>, <code>winRate</code>,
            <code>matchesWon</code>, or <code>highestCheckout</code>
        </div>
    </div>

    <div class="endpoint">
        <span class="method get">GET</span>
        <span class="path">/api/stats/matches</span>
        <div class="description">Get overall match statistics</div>
    </div>

    <div class="endpoint">
        <span class="method get">GET</span>
        <span class="path">/api/stats/leaderboard</span>
        <div class="description">Get complete player leaderboard</div>
    </div>

    <h2>📝 Example Usage</h2>
    <h3>Create a player:</h3>
    <pre>curl -X POST http://localhost:8080/api/players \
  -H "Content-Type: application/json" \
  -d '{"name": "Michael van Gerwen", "nickname": "Mighty Mike"}'</pre>

    <h3>Get all players:</h3>
    <pre>curl http://localhost:8080/api/players</pre>

    <h3>Get player statistics:</h3>
    <pre>curl http://localhost:8080/api/stats/player/1</pre>

    <h3>Create a match:</h3>
    <pre>curl -X POST http://localhost:8080/api/matches \
  -H "Content-Type: application/json" \
  -d '{"player1Id": 1, "player2Id": 2, "bestOf": 5}'</pre>

    <h2>🔄 Response Format</h2>
    <p>All responses follow this structure:</p>
    <pre>{
  "success": true,
  "data": { ... },
  "message": "Optional message"
}</pre>

    <h2>❌ Error Format</h2>
    <pre>{
  "error": "ERROR_CODE",
  "message": "Human readable error message"
}</pre>

    <p style="margin-top: 40px; text-align: center; color: #7f8c8d;">
        🎯 DartsMaster API v1.0.0 | Built with Ktor & Kotlin
    </p>
</body>
</html>
    """.trimIndent()
}
