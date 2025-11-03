package nl.dartsmasters.api.mappers

import nl.dartsmasters.api.dto.*
import nl.dartsmasters.domain.*
import nl.dartsmasters.stats.StatsService

/**
 * Mapper functions to convert domain models to DTOs
 * Demonstrates separation of concerns
 */

fun Player.toDTO(): PlayerDTO {
    return PlayerDTO(
        id = this.id,
        name = this.name,
        nickname = this.nickname,
        averageScore = this.averageScore
    )
}

fun Visit.toDTO(): VisitDTO {
    return VisitDTO(
        dart1 = this.dart1,
        dart2 = this.dart2,
        dart3 = this.dart3,
        playerId = this.playerId,
        totalScore = this.totalScore
    )
}

fun Leg.toDTO(): LegDTO {
    return LegDTO(
        player1Id = this.player1Id,
        player2Id = this.player2Id,
        player1Score = this.player1Score,
        player2Score = this.player2Score,
        winnerId = this.winnerId,
        isFinished = this.isFinished,
        visits = this.visits.map { it.toDTO() }
    )
}

fun Match.toDTO(): MatchDTO {
    val score = this.getScore()
    return MatchDTO(
        id = this.id,
        player1 = this.player1.toDTO(),
        player2 = this.player2.toDTO(),
        bestOf = this.bestOf,
        winnerId = this.winnerId,
        isFinished = this.isFinished,
        score = ScoreDTO(score.first, score.second),
        legs = this.legs.map { it.toDTO() }
    )
}

fun StatsService.PlayerStats.toDTO(): PlayerStatsDTO {
    return PlayerStatsDTO(
        player = this.player.toDTO(),
        matchesPlayed = this.matchesPlayed,
        matchesWon = this.matchesWon,
        legsWon = this.legsWon,
        average = this.average,
        highestCheckout = this.highestCheckout,
        winRate = this.winRate
    )
}
