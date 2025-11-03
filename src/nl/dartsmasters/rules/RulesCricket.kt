package nl.dartsmasters.rules

import nl.dartsmasters.domain.Leg
import nl.dartsmasters.domain.Visit

/**
 * Implementation of Cricket rules (simplified version)
 * Demonstrates another concrete implementation showing polymorphism
 */
class RulesCricket : Rules {
    override val name: String = "Cricket"
    override val startingScore: Int = 0  // Cricket doesn't use traditional scoring

    private val targetNumbers = setOf(15, 16, 17, 18, 19, 20, 25)  // Numbers to hit in Cricket

    /**
     * Cricket validation is different from 501
     * This simplified version just checks basic validity
     */
    override fun isValidVisit(visit: Visit, currentScore: Int): Boolean {
        // In Cricket, any visit is technically valid
        // More complex rules would track which numbers are "closed"
        return visit.totalScore in 0..180
    }

    override fun isLegFinished(leg: Leg): Boolean {
        // Simplified: just check if leg is marked as finished
        return leg.isFinished
    }

    override fun getDescription(): String {
        return "Cricket - Close numbers 15-20 and bullseye before opponent. Most points wins."
    }

    /**
     * Extension function demonstrating Kotlin feature
     */
    fun getTargetNumbers(): Set<Int> = targetNumbers
}
