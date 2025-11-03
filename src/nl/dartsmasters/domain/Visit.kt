package nl.dartsmasters.domain

/**
 * Represents a single visit (3 darts throw) in a leg
 * Demonstrates validation and immutability
 */
data class Visit(
    val dart1: Int,
    val dart2: Int,
    val dart3: Int,
    val playerId: Int
) {
    init {
        // Validation in init block
        require(dart1 in 0..180) { "Dart 1 score must be between 0 and 180" }
        require(dart2 in 0..180) { "Dart 2 score must be between 0 and 180" }
        require(dart3 in 0..180) { "Dart 3 score must be between 0 and 180" }
    }

    // Computed property
    val totalScore: Int
        get() = dart1 + dart2 + dart3

    // Method overloading - different ways to create a visit
    companion object {
        fun singleScore(score: Int, playerId: Int) = Visit(score, 0, 0, playerId)

        fun doubleScore(score1: Int, score2: Int, playerId: Int) = Visit(score1, score2, 0, playerId)
    }
}
