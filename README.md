# DartsMaster - Kotlin Tournament Manager

Een complete Kotlin applicatie voor het beheren en analyseren van dartstoernooien met zowel een **console applicatie** als een **REST API**. Dit project demonstreert geavanceerde Kotlin concepten, zowel objectgeoriënteerd als functioneel.

## 🎯 Features

### Console Applicatie
- **Speler Management**: Maak en beheer dartsplayers met statistieken
- **Flexibele Regels**: Verschillende spelformaten (501, Cricket) via polymorfisme
- **Tournament Formats**: Round-robin en knockout scheduling
- **Statistieken**: Uitgebreide speler- en match-statistieken
- **Validatie**: Composable validators met higher-order functions
- **Repository**: Generieke data storage met functionele queries

### REST API (Ktor)
- **RESTful Endpoints**: Complete CRUD voor Players, Matches, Statistics
- **JSON API**: kotlinx.serialization voor type-safe JSON
- **Error Handling**: Consistent error response format
- **CORS**: Enabled voor frontend development
- **Interactive Docs**: HTML documentatie op `/api/docs`
- **Health Check**: Monitoring endpoint

## 📁 Project Structuur

```
src/
├── Main.kt                              # Console app entry point
└── nl/dartsmasters/
    ├── domain/                          # Core domain models
    ├── rules/                           # Game rules (501, Cricket)
    ├── scheduling/                      # Tournament scheduling
    ├── tournament/                      # Tournament management
    ├── stats/                           # Statistics calculations
    ├── validation/                      # Composable validators
    ├── repository/                      # Generic repository
    └── api/                             # REST API (Ktor)
        ├── Application.kt               # Ktor server
        ├── dto/                         # Data Transfer Objects
        ├── mappers/                     # Domain ↔ DTO mappers
        ├── routes/                      # API routes
        └── services/                    # Business logic layer
```

## 🚀 Uitvoeren

### REST API (Aanbevolen)

**Met Gradle:**
```bash
./gradlew run
```

**In IntelliJ IDEA:**
1. Open `src/nl/dartsmasters/api/Application.kt`
2. Run de applicatie
3. API draait op: **http://localhost:8080**

**Documentatie:** http://localhost:8080/api/docs

### Console Applicatie

**Met Gradle:**
```bash
./gradlew runConsole
```

**In IntelliJ IDEA:**
1. Open `src/Main.kt`
2. Run 'MainKt'

## Demo Output

De applicatie demonstreert:

1. **Players**: Creatie met companion objects, nullable types
2. **Rules & Polymorphism**: Verschillende spelregels via interfaces
3. **Round-Robin Tournament**: Volledige tournament simulatie
4. **Validators**: Higher-order functions voor validatie
5. **Repository**: Generieke data operations
6. **Functional Concepts**: Lambdas, scope functions, collection operations

## Gebruikte Kotlin Concepten

### Objectgeoriënteerd
- Data classes en reguliere classes
- Interfaces en implementaties
- Inheritance en polymorfisme
- Encapsulation met backing fields
- Companion objects en factory methods
- Object singletons
- Extension functions
- Visibility modifiers
- Delegated properties (lazy)

### Functioneel Programmeren
- Higher-order functions
- Lambda expressions (implicit `it`, trailing syntax)
- Lambda with receiver (DSL-style)
- Scope functions (let, apply, also, run)
- Pure functions
- Immutability
- Function types en type aliases
- Collection operations (map, filter, fold, etc.)
- Infix functions
- Sequences (lazy evaluation)

### Generics
- Generic classes met type constraints
- Generic functions
- Variance (in/out)

### Andere Features
- Nullable types (?, !!, ?:, ?.)
- When expressions
- String templates
- Destructuring declarations
- Ranges
- Exception handling (require, check, throw)

## Code Highlights

### DSL-Style Tournament Builder
```kotlin
val tournament = Tournament.build(
    name = "Premier League",
    rules = Rules501(),
    scheduler = RoundRobinScheduler()
) {
    addPlayers(player1, player2, player3, player4)
}
```

### Composable Validators
```kotlin
val validator = buildValidator<Player> {
    rule("Name must be at least 3 characters") { it.name.length >= 3 }
    rule("Average cannot be negative") { it.averageScore >= 0 }
}
```

### Generic Repository
```kotlin
val playerRepo = Repository<Player>()
val filtered = playerRepo having { it.id > 2 }
val result = playerRepo.query()
    .where { it.id > 1 }
    .where { it.name.contains("e") }
    .execute()
```

## Toekomstige Uitbreidingen

- Persistentie met database
- Web API (Ktor)
- Real-time score updates
- Meer game modes
- Player ELO ratings
- Tournament brackets visualization

## Auteur

Kotlin programming project demonstratie

## Licentie

Educational use only
