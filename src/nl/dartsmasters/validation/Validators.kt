package nl.dartsmasters.validation

import nl.dartsmasters.domain.Leg
import nl.dartsmasters.domain.Match
import nl.dartsmasters.domain.Player
import nl.dartsmasters.domain.Visit
import nl.dartsmasters.rules.Rules

/**
 * Validators using higher-order functions and functional programming
 * Demonstrates function types, lambda expressions, and composable validation
 */
object Validators {

    // Type aliases for better readability
    typealias ValidationResult = Pair<Boolean, String>
    typealias Validator<T> = (T) -> ValidationResult

    /**
     * Create a successful validation result
     */
    fun success(): ValidationResult = true to "Valid"

    /**
     * Create a failed validation result
     */
    fun failure(message: String): ValidationResult = false to message

    /**
     * Combine multiple validators into one
     * Higher-order function that takes list of validators and returns a single validator
     */
    fun <T> combineValidators(vararg validators: Validator<T>): Validator<T> {
        return { value ->
            // Execute all validators and find first failure, or return success
            validators
                .map { validator -> validator(value) }
                .firstOrNull { !it.first }
                ?: success()
        }
    }

    /**
     * Create a validator from a predicate
     * Higher-order function that converts a simple boolean check into a validator
     */
    fun <T> fromPredicate(
        predicate: (T) -> Boolean,
        errorMessage: String
    ): Validator<T> {
        return { value ->
            if (predicate(value)) success()
            else failure(errorMessage)
        }
    }

    /**
     * Player validators
     */
    object PlayerValidators {
        val notEmpty: Validator<Player> = fromPredicate(
            { it.name.isNotBlank() },
            "Player name cannot be empty"
        )

        val validAverage: Validator<Player> = fromPredicate(
            { it.averageScore >= 0 && it.averageScore <= 180 },
            "Player average must be between 0 and 180"
        )

        // Combine validators
        val standard: Validator<Player> = combineValidators(notEmpty, validAverage)
    }

    /**
     * Visit validators
     */
    object VisitValidators {
        val validScores: Validator<Visit> = { visit ->
            when {
                visit.dart1 < 0 || visit.dart1 > 180 -> failure("Dart 1 score invalid")
                visit.dart2 < 0 || visit.dart2 > 180 -> failure("Dart 2 score invalid")
                visit.dart3 < 0 || visit.dart3 > 180 -> failure("Dart 3 score invalid")
                else -> success()
            }
        }

        val validTotal: Validator<Visit> = fromPredicate(
            { it.totalScore <= 180 },
            "Total score cannot exceed 180"
        )

        // Lambda with complex logic
        val realistic: Validator<Visit> = { visit ->
            // Check if individual dart scores are realistic (0-60 for single dart)
            val dartsValid = listOf(visit.dart1, visit.dart2, visit.dart3)
                .all { it in 0..60 }

            if (dartsValid) success()
            else failure("Individual dart scores must be between 0 and 60")
        }

        val standard: Validator<Visit> = combineValidators(validScores, validTotal)
    }

    /**
     * Leg validators with rules
     */
    object LegValidators {
        /**
         * Create a validator for a leg based on rules
         * Returns a function that validates a leg
         */
        fun forRules(rules: Rules): Validator<Leg> = { leg ->
            val isValid = rules.isLegFinished(leg)
            if (isValid || !leg.isFinished) success()
            else failure("Leg does not satisfy rules: ${rules.name}")
        }

        val hasVisits: Validator<Leg> = fromPredicate(
            { it.visits.isNotEmpty() },
            "Leg must have at least one visit"
        )

        val validPlayers: Validator<Leg> = { leg ->
            if (leg.player1Id != leg.player2Id) success()
            else failure("Players must be different")
        }

        /**
         * Validator that checks all visits in a leg
         * Demonstrates higher-order function with nested validation
         */
        fun allVisitsValid(visitValidator: Validator<Visit>): Validator<Leg> = { leg ->
            leg.visits
                .map { visit -> visitValidator(visit) }
                .firstOrNull { !it.first }
                ?: success()
        }
    }

    /**
     * Match validators
     */
    object MatchValidators {
        val differentPlayers: Validator<Match> = fromPredicate(
            { it.player1.id != it.player2.id },
            "Match players must be different"
        )

        val validBestOf: Validator<Match> = fromPredicate(
            { it.bestOf > 0 && it.bestOf % 2 == 1 },
            "BestOf must be positive and odd"
        )

        val standard: Validator<Match> = combineValidators(differentPlayers, validBestOf)

        /**
         * Validator with closure capturing external state
         */
        fun hasMinimumLegs(minimum: Int): Validator<Match> = fromPredicate(
            { it.legs.size >= minimum },
            "Match must have at least $minimum legs"
        )
    }

    /**
     * Extension function for easy validation
     * Demonstrates extension functions with generics
     */
    fun <T> T.validate(validator: Validator<T>): ValidationResult = validator(this)

    /**
     * Extension function that throws on validation failure
     */
    fun <T> T.validateOrThrow(validator: Validator<T>): T {
        val (isValid, message) = validator(this)
        if (!isValid) throw IllegalArgumentException(message)
        return this
    }

    /**
     * Infix function for readable validation
     * Demonstrates infix notation
     */
    infix fun <T> T.isValidBy(validator: Validator<T>): Boolean {
        return validator(this).first
    }

    /**
     * Collection validators
     * Higher-order function working on collections
     */
    fun <T> all(validator: Validator<T>): Validator<List<T>> = { list ->
        list.map { validator(it) }
            .firstOrNull { !it.first }
            ?: success()
    }

    /**
     * Conditional validator
     * Only applies validator if condition is met
     */
    fun <T> conditional(
        condition: (T) -> Boolean,
        validator: Validator<T>
    ): Validator<T> = { value ->
        if (condition(value)) validator(value)
        else success()
    }

    /**
     * Async-style validator (simulated)
     * Demonstrates function returning function
     */
    fun <T> lazy(validator: Validator<T>): () -> Validator<T> = {
        validator
    }

    /**
     * Demonstration of lambda with receiver
     * DSL-style validation builder
     */
    class ValidationBuilder<T> {
        private val validators = mutableListOf<Validator<T>>()

        fun rule(errorMessage: String, predicate: (T) -> Boolean) {
            validators.add(fromPredicate(predicate, errorMessage))
        }

        fun custom(validator: Validator<T>) {
            validators.add(validator)
        }

        fun build(): Validator<T> = combineValidators(*validators.toTypedArray())
    }

    /**
     * Build a validator using DSL style
     * Lambda with receiver demonstrating advanced Kotlin features
     */
    fun <T> buildValidator(block: ValidationBuilder<T>.() -> Unit): Validator<T> {
        return ValidationBuilder<T>().apply(block).build()
    }
}

/**
 * Example extension for readable validation chains
 */
fun Player.isValid(): Boolean {
    return Validators.PlayerValidators.standard(this).first
}

/**
 * Example of scope function with validation
 */
fun <T> T.validateWith(validator: Validators.Validator<T>): T {
    return this.also {
        val (isValid, message) = validator(it)
        if (!isValid) println("Validation warning: $message")
    }
}
