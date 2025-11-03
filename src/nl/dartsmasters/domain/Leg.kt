package nl.dartsmasters.domain

/**
 * Represents a single leg in a match
 * Demonstrates mutability where needed, collections, and business logic
 */
class Leg(
    val player1Id: Int,
    val player2Id: Int,
    val startingScore: Int = 501
) {
    private val _visits = mutableListOf<Visit>()
    val visits: List<Visit> get() = _visits.toList()  // Immutable view

    private var _player1Score = startingScore
    private var _player2Score = startingScore

    val player1Score: Int get() = _player1Score
    val player2Score: Int get() = _player2Score

    var winnerId: Int? = null
        private set

    val isFinished: Boolean
        get() = winnerId != null

    /**
     * Add a visit to this leg
     * Demonstrates exception handling and business logic
     */
    fun addVisit(visit: Visit) {
        if (isFinished) {
            throw IllegalStateException("Cannot add visit to finished leg")
        }

        _visits.add(visit)

        // Update scores
        when (visit.playerId) {
            player1Id -> {
                _player1Score -= visit.totalScore
                if (_player1Score == 0) winnerId = player1Id
                else if (_player1Score < 0) _player1Score += visit.totalScore  // Bust
            }
            player2Id -> {
                _player2Score -= visit.totalScore
                if (_player2Score == 0) winnerId = player2Id
                else if (_player2Score < 0) _player2Score += visit.totalScore  // Bust
            }
            else -> throw IllegalArgumentException("Visit player ID does not match leg players")
        }
    }

    /**
     * Calculate average for a player in this leg
     * Demonstrates filtering and functional operations
     */
    fun calculateAverage(playerId: Int): Double {
        val playerVisits = _visits.filter { it.playerId == playerId }
        return if (playerVisits.isEmpty()) 0.0
        else playerVisits.map { it.totalScore }.average()
    }

    /**
     * Get highest checkout
     */
    fun getHighestCheckout(): Int = _visits.maxOfOrNull { it.totalScore } ?: 0
}
