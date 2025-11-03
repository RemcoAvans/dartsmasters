package nl.dartsmasters.api.services

import nl.dartsmasters.domain.Player
import nl.dartsmasters.repository.Repository

/**
 * Service layer for Player operations
 * Demonstrates separation of concerns and business logic
 */
class PlayerService {
    private val playerRepository = Repository<Player>()

    fun getAllPlayers(): List<Player> {
        return playerRepository.findAll()
    }

    fun getPlayerById(id: Int): Player? {
        return playerRepository.findById(id)
    }

    fun createPlayer(name: String, nickname: String?): Player {
        val player = Player.create(name, nickname)
        playerRepository.add(player)
        return player
    }

    fun updatePlayer(id: Int, name: String?, nickname: String?): Player? {
        val player = playerRepository.findById(id) ?: return null

        val updatedPlayer = player.copy(
            name = name ?: player.name,
            nickname = nickname ?: player.nickname
        )

        playerRepository.update(id) { updatedPlayer }
        return playerRepository.findById(id)
    }

    fun deletePlayer(id: Int): Boolean {
        return playerRepository.remove(id)
    }

    fun findPlayersByName(name: String): List<Player> {
        return playerRepository.findWhere { it.name.contains(name, ignoreCase = true) }
    }

    fun getPlayerCount(): Int {
        return playerRepository.count()
    }
}
