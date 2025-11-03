package nl.dartsmasters.rules

import nl.dartsmasters.domain.Leg
import nl.dartsmasters.domain.Visit

/**
 * Implementation of 501 rules
 * Demonstrates concrete implementation of interface and override
 */
class Rules501 : Rules {
    override val name: String = "501"
    override val startingScore: Int = 501

    /**
     * In 501, a visit is valid if:
     * - It doesn't reduce score below 0 (bust)
     * - If it reduces to 0, the last dart must be a double
     */
    override fun isValidVisit(visit: Visit, currentScore: Int): Boolean {
        val newScore = currentScore - visit.totalScore

        // Check for bust
        if (newScore < 0) return false

        // If exact finish, last dart should be a double (simplified: score is even and <= 40)
        // In real darts this is more complex, but this demonstrates the concept
        if (newScore == 0) {
            return visit.dart3 in listOf(2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30, 32, 34, 36, 38, 40)
        }

        return true
    }

    override fun isLegFinished(leg: Leg): Boolean {
        return leg.isFinished
    }

    override fun getDescription(): String {
        return "501 - Start at 501, first to exactly 0 wins. Must finish on a double."
    }

    // Companion object demonstrating singleton pattern alternative
    companion object {
        private val instance by lazy { Rules501() }  // Delegated property with lazy initialization

        fun getInstance(): Rules501 = instance
    }
}
