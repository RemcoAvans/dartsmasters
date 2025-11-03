# DartsMaster - Kotlin Concepten Overzicht

## Objectgeoriënteerde Concepten

### 1. Klassen en Data Classes
- **Player.kt**: Data class met immutable properties
- **Match.kt**: Reguliere class met mutable state management
- **Leg.kt**: Class met encapsulation en business logic
- **Visit.kt**: Data class met validatie in init block

### 2. Interfaces en Abstractie
- **Rules.kt**: Interface voor spelregels
- **Scheduler.kt**: Interface voor tournament scheduling
- **HasId.kt**: Interface als type constraint voor generics

### 3. Inheritance en Polymorfisme
- **Rules501.kt**: Concrete implementatie van Rules interface
- **RulesCricket.kt**: Alternatieve implementatie van Rules interface
- **RoundRobinScheduler.kt**: Implementatie van Scheduler
- **KnockoutScheduler.kt**: Alternatieve Scheduler implementatie

### 4. Encapsulation
- Private backing fields met public read-only properties in Match en Leg
- Private companion object fields met factory methods
- Visibility modifiers (private, public, protected)

### 5. Companion Objects
- **Player.kt**: Factory method `create()` met ID generation
- **Match.kt**: Factory method voor match creation
- **Rules501.kt**: Singleton-achtig pattern met lazy initialization

### 6. Object Singletons
- **RulesFactory.kt**: Object singleton voor factory pattern
- **StatsService.kt**: Stateless service als object singleton
- **Validators.kt**: Object met utility functies

### 7. Extension Functions
- **Tournament.kt**: `printStandings()` extension function
- **Repository.kt**: `findByIds()`, `having`, `lazyFilter()` extensions
- **Validators.kt**: `validate()`, `validateOrThrow()` extensions

### 8. Default en Named Arguments
- Overal gebruikt voor flexibele API's
- bijv. `Player(id, name, nickname = null, averageScore = 0.0)`

### 9. Overloading en Overriding
- **Visit.kt**: Companion object met overloaded factory methods
- Interface implementaties met override keyword

### 10. Delegated Properties
- **Rules501.kt**: `by lazy` voor singleton instance

---

## Functionele Concepten

### 1. Higher-Order Functions
- **Validators.kt**: `combineValidators()`, `fromPredicate()`, `buildValidator()`
- **Repository.kt**: `findWhere()`, `map()`, `filter()` met function parameters
- **StatsService.kt**: `getTopPlayers()` met sortBy function parameter

### 2. Lambda Expressions
- Implicit `it` parameter: `players.filter { it.id > 1 }`
- Explicit parameters: `players.map { player -> player.name }`
- Trailing lambda syntax overal gebruikt

### 3. Lambda with Receiver (DSL)
- **Tournament.kt**: `build()` method met lambda with receiver
- **Validators.kt**: `buildValidator()` met ValidationBuilder
- **Repository.kt**: QueryBuilder met fluent API

### 4. Scope Functions
- **let**: Transformatie en null-safety (`foundRules?.let { ... }`)
- **apply**: Object configuratie (`Tournament().apply { ... }`)
- **also**: Side effects (`player.also { println(...) }`)
- **run**: Scoped execution (`players.run { this.size }`)

### 5. Pure Functions
- **StatsService.kt**: Alle calculate functies zijn pure (geen side effects)
- Immutable data transformaties

### 6. Function Types
- Type aliases in Validators: `typealias Validator<T> = (T) -> ValidationResult`
- Function types als parameters overal

### 7. Immutability
- Data classes zijn immutable
- Public read-only views van mutable collections
- Val over var waar mogelijk

### 8. Collection Operations
- **map**: Transform collecties
- **filter**: Filteren op predicaat
- **flatMap**: Flatten nested collections
- **fold/reduce**: Aggregaties
- **partition**: Split in twee groepen
- **groupBy**: Groeperen op key
- **any/all/none**: Boolean predicates

### 9. Infix Functions
- **Validators.kt**: `isValidBy` infix function
- **Repository.kt**: `having` infix function

### 10. Sequences
- **Repository.kt**: `lazyFilter()` met lazy evaluation

---

## Generics

### 1. Generic Classes
- **Repository.kt**: `Repository<T : HasId>` met type constraint

### 2. Generic Functions
- **Validators.kt**: `combineValidators<T>()`, `fromPredicate<T>()`
- **Repository.kt**: `map<R>()`, `sortedBy<R : Comparable<R>>()`

### 3. Type Constraints
- `T : HasId` constraint op Repository
- `R : Comparable<R>` op sort functies

---

## Exception Handling

### 1. Require/Check
- **Visit.kt**: `require()` in init block voor validatie
- **Tournament.kt**: `require()` voor pre-conditions

### 2. Throw/Catch
- **Leg.kt**: `throw IllegalStateException` bij invalid operations
- **Main.kt**: try-catch bij match simulatie

---

## Speciale Kotlin Features

### 1. Nullable Types
- `String?`, `Int?`, `Player?` overal gebruikt
- Safe calls: `player?.name`
- Elvis operator: `nickname ?: "No nickname"`
- Not-null assertion: `value!!` (vermeden waar mogelijk)

### 2. When Expression
- **RulesFactory.kt**: `when(type)` voor factory pattern
- **Match.kt**: `when(winnerId)` voor winner bepaling

### 3. Property Access Syntax
- Getters en setters met custom logic
- Computed properties: `val totalScore get() = dart1 + dart2 + dart3`

### 4. String Templates
- `"Player: ${player.name}"` overal gebruikt
- Multi-line strings met `""" """.trimIndent()`

### 5. Destructuring
- **Match.kt**: `val (player1Wins, player2Wins) = getScore()`
- **Validators.kt**: `val (isValid, message) = validator(value)`

### 6. Ranges
- `1..5` in for loops
- `score in 0..180` voor validatie

### 7. Type Checks en Casts
- Smart casts na type checks
- `is` operator voor type checking

---

## Demonstratie in Main.kt

De Main.kt demonstreert alle concepten met:
1. Player creation en nullable handling
2. Rules polymorphisme
3. Tournament met round-robin scheduling
4. Match simulatie met legs en visits
5. Validators met higher-order functions
6. Repository met generics en functional operations
7. Alle scope functions (let, apply, also, run)
8. Lambda expressions en trailing syntax
9. Collection operations (map, filter, fold, partition)
10. DSL-style APIs

---

## Project Structuur

```
src/
├── Main.kt                          # Entry point met demo
└── nl/dartsmasters/
    ├── domain/                      # Domain models
    │   ├── Player.kt               # Data class, companion object
    │   ├── Match.kt                # Encapsulation, mutable state
    │   ├── Leg.kt                  # Business logic
    │   └── Visit.kt                # Validation, data class
    ├── rules/                       # Rules abstraction
    │   ├── Rules.kt                # Interface
    │   ├── Rules501.kt             # Implementation
    │   ├── RulesCricket.kt         # Alternative implementation
    │   └── RulesFactory.kt         # Object singleton, factory
    ├── scheduling/                  # Tournament scheduling
    │   ├── Scheduler.kt            # Interface
    │   ├── RoundRobinScheduler.kt  # Implementation
    │   └── KnockoutScheduler.kt    # Alternative implementation
    ├── tournament/                  # Tournament management
    │   └── Tournament.kt           # Composition, DSL builder
    ├── stats/                       # Statistics
    │   └── StatsService.kt         # Pure functions, object singleton
    ├── validation/                  # Validators
    │   └── Validators.kt           # Higher-order functions, DSL
    └── repository/                  # Generic repository
        └── Repository.kt           # Generics, type constraints
```

---

## Belangrijkste Leeruitkomsten

✅ **OO Concepts**: Klassen, interfaces, inheritance, polymorphisme, encapsulation
✅ **FP Concepts**: Higher-order functions, lambdas, pure functions, immutability
✅ **Kotlin Features**: Nullable types, extension functions, data classes, scope functions
✅ **Generics**: Type constraints, generic classes en functions
✅ **DSL**: Lambda with receiver voor fluent APIs
✅ **Collections**: Functional operations op collections
✅ **Exception Handling**: Require, check, throw, catch
✅ **Design Patterns**: Factory, singleton, repository, builder
