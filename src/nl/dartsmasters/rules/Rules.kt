package nl.dartsmasters.rules

import nl.dartsmasters.domain.Leg
import nl.dartsmasters.domain.Visit

/**
 * Interface defining game rules
 * Demonstrates abstraction and polymorphism
 */
interface Rules {
    val name: String
    val startingScore: Int

    /**
     * Validate if a visit is valid according to the rules
     */
    fun isValidVisit(visit: Visit, currentScore: Int): Boolean

    /**
     * Check if the leg is finished according to the rules
     */
    fun isLegFinished(leg: Leg): Boolean

    /**
     * Get description of the rules
     */
    fun getDescription(): String
}
