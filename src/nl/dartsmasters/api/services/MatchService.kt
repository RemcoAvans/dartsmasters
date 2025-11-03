package nl.dartsmasters.api.services

import nl.dartsmasters.domain.Match
import nl.dartsmasters.domain.Leg
import nl.dartsmasters.domain.Visit
import nl.dartsmasters.repository.Repository

/**
 * Service layer for Match operations
 */
class MatchService(private val playerService: PlayerService) {
    private val matchRepository = Repository<Match>()

    fun getAllMatches(): List<Match> {
        return matchRepository.findAll()
    }

    fun getMatchById(id: Int): Match? {
        return matchRepository.findById(id)
    }

    fun createMatch(player1Id: Int, player2Id: Int, bestOf: Int): Match? {
        val player1 = playerService.getPlayerById(player1Id) ?: return null
        val player2 = playerService.getPlayerById(player2Id) ?: return null

        if (player1Id == player2Id) {
            throw IllegalArgumentException("Players must be different")
        }

        val match = Match.create(player1, player2, bestOf)
        matchRepository.add(match)
        return match
    }

    fun addLegToMatch(matchId: Int, leg: Leg): Match? {
        val match = matchRepository.findById(matchId) ?: return null
        match.addLeg(leg)
        return match
    }

    fun getFinishedMatches(): List<Match> {
        return matchRepository.findWhere { it.isFinished }
    }

    fun getPendingMatches(): List<Match> {
        return matchRepository.findWhere { !it.isFinished }
    }

    fun getMatchesForPlayer(playerId: Int): List<Match> {
        return matchRepository.findWhere {
            it.player1.id == playerId || it.player2.id == playerId
        }
    }
}
