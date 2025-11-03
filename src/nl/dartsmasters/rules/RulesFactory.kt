package nl.dartsmasters.rules

/**
 * Factory for creating rules
 * Demonstrates factory pattern and when expression
 */
object RulesFactory {
    enum class RuleType {
        RULES_501,
        CRICKET
    }

    /**
     * Create rules based on type
     * Demonstrates object singleton, enum, and when expression
     */
    fun createRules(type: RuleType): Rules = when (type) {
        RuleType.RULES_501 -> Rules501()
        RuleType.CRICKET -> RulesCricket()
    }

    /**
     * Get all available rule types
     * Demonstrates working with enums
     */
    fun getAllRuleTypes(): List<RuleType> = RuleType.values().toList()

    /**
     * Get rule by name (case-insensitive)
     * Demonstrates nullable return and functional operators
     */
    fun getRulesByName(name: String): Rules? {
        return getAllRuleTypes()
            .map { createRules(it) }
            .firstOrNull { it.name.equals(name, ignoreCase = true) }
    }
}
