import nl.dartsmasters.domain.*
import nl.dartsmasters.rules.*
import nl.dartsmasters.scheduling.*
import nl.dartsmasters.tournament.*
import nl.dartsmasters.stats.StatsService
import nl.dartsmasters.validation.Validators
import nl.dartsmasters.validation.isValid
import nl.dartsmasters.validation.Validators.isValidBy
import nl.dartsmasters.repository.Repository
import nl.dartsmasters.repository.having
import nl.dartsmasters.tournament.printStandings

/**
 * DartsMaster - Main entry point
 * Demonstrates all OO and FP concepts in Kotlin
 */
fun main() {
    println("=".repeat(60))
    println("           DARTS MASTER - Tournament Manager")
    println("=".repeat(60))

    // Create demo players
    demonstratePlayers()

    // Demonstrate rules
    demonstrateRules()

    // Demonstrate tournament with round-robin
    demonstrateRoundRobinTournament()

    // Demonstrate validators
    demonstrateValidators()

    // Demonstrate repository
    demonstrateRepository()

    // Demonstrate functional programming concepts
    demonstrateFunctionalConcepts()

    println("\n" + "=".repeat(60))
    println("           Demo Complete!")
    println("=".repeat(60))
}

/**
 * Demonstrate Player creation and features
 * Shows: data classes, nullable types, companion objects, extension-like methods
 */
fun demonstratePlayers() {
    println("\n\n### 1. PLAYERS ###")

    // Create players using factory method (companion object)
    val player1 = Player.create("Michael van Gerwen", "Mighty Mike")
    val player2 = Player.create("Peter Wright", "Snakebite")
    val player3 = Player.create("Gerwyn Price", "The Iceman")
    val player4 = Player.create("Gary Anderson")  // No nickname

    // Display names showing nullable handling
    println("Players created:")
    listOf(player1, player2, player3, player4).forEach { player ->
        println("  - ${player.getDisplayName()}")  // Elvis operator inside getDisplayName()
    }
}

/**
 * Demonstrate rules polymorphism
 * Shows: interfaces, concrete implementations, factory pattern, object singleton
 */
fun demonstrateRules() {
    println("\n\n### 2. RULES & POLYMORPHISM ###")

    // Using factory to create rules
    val rules501 = RulesFactory.createRules(RulesFactory.RuleType.RULES_501)
    val rulesCricket = RulesFactory.createRules(RulesFactory.RuleType.CRICKET)

    // Polymorphism - same interface, different implementations
    val allRules: List<Rules> = listOf(rules501, rulesCricket)

    println("Available game rules:")
    allRules.forEach { rules ->
        println("  - ${rules.name}: ${rules.getDescription()}")
    }

    // Demonstrate rules lookup by name
    val foundRules = RulesFactory.getRulesByName("501")
    foundRules?.let {
        println("\nFound rules by name: ${it.name}")
    } ?: println("\nRules not found")
}

/**
 * Demonstrate complete tournament
 * Shows: composition, scheduling, match simulation
 */
fun demonstrateRoundRobinTournament() {
    println("\n\n### 3. ROUND-ROBIN TOURNAMENT ###")

    // Create players
    val mvg = Player.create("Michael van Gerwen", "Mighty Mike")
    val wright = Player.create("Peter Wright", "Snakebite")
    val price = Player.create("Gerwyn Price", "The Iceman")
    val anderson = Player.create("Gary Anderson")

    // Create tournament using builder pattern (lambda with receiver)
    val tournament = Tournament.build(
        name = "Premier League",
        rules = Rules501(),
        scheduler = RoundRobinScheduler()
    ) {
        // Lambda with receiver - 'this' refers to Tournament
        addPlayers(mvg, wright, price, anderson)
    }

    println(tournament.getSummary())

    // Schedule matches
    tournament.scheduleMatches(bestOf = 3)
    println("\nMatches scheduled:")
    tournament.matches.forEach { match ->
        println("  Match ${match.id}: ${match.player1.name} vs ${match.player2.name}")
    }

    // Simulate some matches
    println("\n### Simulating matches... ###")
    simulateMatch(tournament.matches[0])  // MVG vs Wright
    simulateMatch(tournament.matches[1])  // MVG vs Price

    // Show standings using extension function
    tournament.printStandings()

    // Demonstrate filtering
    println("\nFinished matches:")
    tournament.getFinishedMatches().forEach { match ->
        val winner = match.getWinner()
        println("  Match ${match.id}: Winner = ${winner?.name ?: "None"}")
    }

    // Demonstrate statistics
    println("\n### STATISTICS ###")
    val stats = StatsService.calculatePlayerStats(mvg, tournament.matches)
    println(stats.format())
}

/**
 * Simulate a match with legs and visits
 * Demonstrates working with mutable state in controlled way
 */
fun simulateMatch(match: Match) {
    println("\nSimulating: ${match.player1.name} vs ${match.player2.name}")

    // Play 2 legs (best of 3, so someone wins 2-0)
    repeat(2) { legIndex ->
        val leg = Leg(match.player1.id, match.player2.id, 501)

        // Simulate some visits (simplified - player 1 always wins)
        // In real scenario, this would be more complex
        repeat(15) { visitIndex ->
            val playerId = if (visitIndex % 2 == 0) match.player1.id else match.player2.id
            val score = (40..60).random()

            try {
                leg.addVisit(Visit(score, 0, 0, playerId))
            } catch (e: IllegalStateException) {
                // Leg finished
            }
        }

        // Force finish for demo (set winner)
        if (!leg.isFinished) {
            // Manually set winner by reaching exactly 0
            while (!leg.isFinished) {
                try {
                    leg.addVisit(Visit(leg.player1Score, 0, 0, match.player1.id))
                } catch (e: IllegalStateException) {
                    break
                }
            }
        }

        match.addLeg(leg)
        println("  Leg ${legIndex + 1} finished. Average: ${leg.calculateAverage(match.player1.id)}")
    }

    println("  Match finished! Winner: ${match.getWinner()?.name}")
}

/**
 * Demonstrate validators with higher-order functions
 * Shows: function types, lambda expressions, composable functions
 */
fun demonstrateValidators() {
    println("\n\n### 4. VALIDATORS (Higher-Order Functions) ###")

    val player = Player.create("John Doe")
    val visit = Visit(60, 45, 30, player.id)

    // Using predefined validators
    val playerResult = Validators.PlayerValidators.standard(player)
    println("Player validation: ${if (playerResult.first) "Valid" else "Invalid - ${playerResult.second}"}")

    val visitResult = Validators.VisitValidators.standard(visit)
    println("Visit validation: ${if (visitResult.first) "Valid" else "Invalid - ${visitResult.second}"}")

    // Using extension functions
    println("Player is valid (extension): ${player.isValid()}")

    // Using infix notation
    val isValidInfix = visit isValidBy Validators.VisitValidators.standard
    println("Visit is valid (infix): $isValidInfix")

    // DSL-style validator builder
    val customValidator = Validators.buildValidator<Player> {
        rule("Name must be at least 3 characters") { it.name.length >= 3 }
        rule("Average cannot be negative") { it.averageScore >= 0 }
    }

    val customResult = customValidator(player)
    println("Custom validation: ${if (customResult.first) "Valid" else "Invalid - ${customResult.second}"}")
}

/**
 * Demonstrate generic repository
 * Shows: generics, type constraints, functional operations
 */
fun demonstrateRepository() {
    println("\n\n### 5. GENERIC REPOSITORY ###")

    // Create repository for players
    val playerRepo = Repository<Player>()

    // Add players
    val players = listOf(
        Player.create("Michael van Gerwen"),
        Player.create("Peter Wright"),
        Player.create("Gerwyn Price"),
        Player.create("Gary Anderson")
    )

    players.forEach { playerRepo.add(it) }
    println("Added ${playerRepo.count()} players to repository")

    // Find by ID
    val found = playerRepo.findById(1)
    println("Found player by ID: ${found?.name}")

    // Find with predicate
    val filtered = playerRepo.findWhere { it.name.startsWith("G") }
    println("Players starting with 'G': ${filtered.map { it.name }}")

    // Using infix notation
    val infixResult = playerRepo having { it.id > 2 }
    println("Players with ID > 2 (infix): ${infixResult.map { it.name }}")

    // Query builder (DSL)
    val queryResult = playerRepo.query()
        .where { it.id > 1 }
        .where { it.name.contains("e") }
        .execute()
    println("Query builder result: ${queryResult.map { it.name }}")

    // Generic operations
    val sorted = playerRepo.sortedBy { it.name }
    println("Sorted by name: ${sorted.map { it.name }}")

    // Grouping
    val grouped = playerRepo.groupBy { it.name.first() }
    println("Grouped by first letter: ${grouped.keys}")
}

/**
 * Demonstrate functional programming concepts
 * Shows: lambdas, higher-order functions, scope functions, pure functions
 */
fun demonstrateFunctionalConcepts() {
    println("\n\n### 6. FUNCTIONAL PROGRAMMING CONCEPTS ###")

    val players = listOf(
        Player.create("Player A"),
        Player.create("Player B"),
        Player.create("Player C")
    )

    // Lambda expressions
    println("\n--- Lambda Expressions ---")
    val names = players.map { it.name }  // Implicit 'it'
    println("Names (map): $names")

    // Filter with lambda
    val filtered = players.filter { player -> player.id > 1 }  // Explicit parameter
    println("Filtered (id > 1): ${filtered.map { it.name }}")

    // Scope functions
    println("\n--- Scope Functions ---")

    // let - transform and use result
    val result = players.first().let { player ->
        "Player: ${player.name}, ID: ${player.id}"
    }
    println("let: $result")

    // apply - configure and return object
    val tournament = Tournament("Test", Rules501(), RoundRobinScheduler()).apply {
        addPlayers(*players.toTypedArray())
        scheduleMatches()
    }
    println("apply: Tournament '${tournament.name}' with ${tournament.matches.size} matches")

    // also - side effects, return original
    val player = players.first().also {
        println("also: Processing player ${it.name}")
    }
    println("also returned: ${player.name}")

    // run - execute block and return result
    val count = players.run {
        println("run: Processing ${this.size} players")
        this.size
    }
    println("run returned: $count")

    // Higher-order functions
    println("\n--- Higher-Order Functions ---")

    // Function as parameter
    fun processPlayers(players: List<Player>, processor: (Player) -> String): List<String> {
        return players.map(processor)
    }

    val processed = processPlayers(players) { player ->
        "Processed: ${player.name}"
    }
    println("Higher-order function result: $processed")

    // Function returning function
    fun createMultiplier(factor: Int): (Int) -> Int {
        return { value -> value * factor }
    }

    val double = createMultiplier(2)
    println("Function returning function: double(5) = ${double(5)}")

    // Trailing lambda syntax
    println("\n--- Trailing Lambda ---")
    players.forEach { player ->
        println("  Processing: ${player.name}")
    }

    // Collection operations (functional style)
    println("\n--- Collection Operations ---")
    val playerIds = players
        .filter { it.id > 1 }
        .map { it.id }
        .sortedDescending()
    println("Chained operations: $playerIds")

    // Partition
    val (highId, lowId) = players.partition { it.id > 2 }
    println("Partition: high=${highId.size}, low=${lowId.size}")

    // Fold (reduce)
    val totalIds = players.fold(0) { acc, player -> acc + player.id }
    println("Fold (sum of IDs): $totalIds")

    // Any, all, none
    println("Any with id > 2: ${players.any { it.id > 2 }}")
    println("All with non-empty name: ${players.all { it.name.isNotEmpty() }}")
    println("None with id < 0: ${players.none { it.id < 0 }}")
}