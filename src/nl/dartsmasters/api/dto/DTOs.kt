package nl.dartsmasters.api.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Objects for API
 * Separates API layer from domain layer
 */

@Serializable
data class PlayerDTO(
    val id: Int,
    val name: String,
    val nickname: String? = null,
    val averageScore: Double = 0.0
)

@Serializable
data class CreatePlayerRequest(
    val name: String,
    val nickname: String? = null
)

@Serializable
data class VisitDTO(
    val dart1: Int,
    val dart2: Int,
    val dart3: Int,
    val playerId: Int,
    val totalScore: Int
)

@Serializable
data class LegDTO(
    val player1Id: Int,
    val player2Id: Int,
    val player1Score: Int,
    val player2Score: Int,
    val winnerId: Int?,
    val isFinished: Boolean,
    val visits: List<VisitDTO>
)

@Serializable
data class MatchDTO(
    val id: Int,
    val player1: PlayerDTO,
    val player2: PlayerDTO,
    val bestOf: Int,
    val winnerId: Int?,
    val isFinished: Boolean,
    val score: ScoreDTO,
    val legs: List<LegDTO>
)

@Serializable
data class ScoreDTO(
    val player1Wins: Int,
    val player2Wins: Int
)

@Serializable
data class TournamentDTO(
    val name: String,
    val rulesName: String,
    val schedulerName: String,
    val players: List<PlayerDTO>,
    val matches: List<MatchDTO>,
    val isComplete: Boolean
)

@Serializable
data class CreateTournamentRequest(
    val name: String,
    val rulesType: String, // "501" or "Cricket"
    val schedulerType: String, // "RoundRobin" or "Knockout"
    val playerIds: List<Int>,
    val bestOf: Int = 5
)

@Serializable
data class PlayerStatsDTO(
    val player: PlayerDTO,
    val matchesPlayed: Int,
    val matchesWon: Int,
    val legsWon: Int,
    val average: Double,
    val highestCheckout: Int,
    val winRate: Double
)

@Serializable
data class AddVisitRequest(
    val dart1: Int,
    val dart2: Int,
    val dart3: Int,
    val playerId: Int
)

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String? = null
)

@Serializable
data class ErrorResponse(
    val error: String,
    val message: String
)
