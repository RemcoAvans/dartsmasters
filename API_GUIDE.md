# DartsMaster REST API Guide

## 🚀 Quick Start

### Starten van de API

**Met Gradle:**
```bash
./gradlew run
```

**In IntelliJ IDEA:**
1. Open `src/nl/dartsmasters/api/Application.kt`
2. Klik op de groene play knop naast `fun main()`

De API draait nu op: **http://localhost:8080**

### API Documentatie

Bezoek **http://localhost:8080/api/docs** voor volledige interactieve documentatie.

---

## 📡 API Endpoints

### Base URL
```
http://localhost:8080/api
```

---

## 🎮 Player Endpoints

### 1. Get All Players
```http
GET /api/players
```

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "Michael van Gerwen",
      "nickname": "Mighty Mike",
      "averageScore": 0.0
    }
  ]
}
```

### 2. Get Player by ID
```http
GET /api/players/{id}
```

### 3. Create Player
```http
POST /api/players
Content-Type: application/json

{
  "name": "Michael van Gerwen",
  "nickname": "Mighty Mike"
}
```

### 4. Update Player
```http
PUT /api/players/{id}
Content-Type: application/json

{
  "name": "Updated Name",
  "nickname": "New Nickname"
}
```

### 5. Delete Player
```http
DELETE /api/players/{id}
```

### 6. Search Players
```http
GET /api/players/search?name=Michael
```

---

## 🎲 Match Endpoints

### 1. Get All Matches
```http
GET /api/matches
```

### 2. Get Match by ID
```http
GET /api/matches/{id}
```

### 3. Create Match
```http
POST /api/matches
Content-Type: application/json

{
  "player1Id": 1,
  "player2Id": 2,
  "bestOf": 5
}
```

### 4. Get Finished Matches
```http
GET /api/matches/finished
```

### 5. Get Pending Matches
```http
GET /api/matches/pending
```

### 6. Get Player Matches
```http
GET /api/matches/player/{playerId}
```

---

## 📊 Statistics Endpoints

### 1. Get Player Stats
```http
GET /api/stats/player/{id}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "player": {
      "id": 1,
      "name": "Michael van Gerwen",
      "nickname": "Mighty Mike",
      "averageScore": 0.0
    },
    "matchesPlayed": 10,
    "matchesWon": 7,
    "legsWon": 21,
    "average": 45.5,
    "highestCheckout": 170,
    "winRate": 70.0
  }
}
```

### 2. Get All Player Stats
```http
GET /api/stats/players
```

### 3. Get Top Players
```http
GET /api/stats/top?count=10&sortBy=winRate
```

**Query Parameters:**
- `count` (optional): Number of players to return (default: 10)
- `sortBy` (optional): Sort field - `average`, `winRate`, `matchesWon`, `highestCheckout`

### 4. Get Match Statistics
```http
GET /api/stats/matches
```

### 5. Get Leaderboard
```http
GET /api/stats/leaderboard
```

---

## 🧪 Testing met cURL

### Create enkele test players
```bash
curl -X POST http://localhost:8080/api/players \
  -H "Content-Type: application/json" \
  -d '{"name": "Michael van Gerwen", "nickname": "Mighty Mike"}'

curl -X POST http://localhost:8080/api/players \
  -H "Content-Type: application/json" \
  -d '{"name": "Peter Wright", "nickname": "Snakebite"}'

curl -X POST http://localhost:8080/api/players \
  -H "Content-Type: application/json" \
  -d '{"name": "Gerwyn Price", "nickname": "The Iceman"}'
```

### Create een match
```bash
curl -X POST http://localhost:8080/api/matches \
  -H "Content-Type: application/json" \
  -d '{"player1Id": 1, "player2Id": 2, "bestOf": 5}'
```

### Get alle matches
```bash
curl http://localhost:8080/api/matches
```

### Get player statistics
```bash
curl http://localhost:8080/api/stats/player/1
```

### Get leaderboard
```bash
curl http://localhost:8080/api/stats/leaderboard
```

---

## 🔧 Testing met HTTPie

Als je HTTPie hebt geïnstalleerd (`brew install httpie`):

```bash
# Create player
http POST :8080/api/players name="Michael van Gerwen" nickname="Mighty Mike"

# Get all players
http :8080/api/players

# Create match
http POST :8080/api/matches player1Id:=1 player2Id:=2 bestOf:=5

# Get stats
http :8080/api/stats/leaderboard
```

---

## 🐛 Response Formats

### Success Response
```json
{
  "success": true,
  "data": { ... },
  "message": "Optional success message"
}
```

### Error Response
```json
{
  "error": "ERROR_CODE",
  "message": "Human readable error message"
}
```

### Common Error Codes
- `INVALID_ID` - Invalid or missing ID parameter
- `NOT_FOUND` - Resource not found
- `INVALID_REQUEST` - Invalid request body
- `CREATE_FAILED` - Failed to create resource
- `UPDATE_FAILED` - Failed to update resource

---

## 🔐 CORS

CORS is enabled voor alle origins tijdens development. Voor productie zou je dit moeten beperken.

---

## 📝 Health Check

```http
GET /health
```

**Response:**
```json
{
  "status": "UP",
  "service": "DartsMaster API",
  "timestamp": 1234567890
}
```

---

## 🎯 Postman Collection

Import deze URL in Postman voor ready-to-use requests:
```
http://localhost:8080/api/docs
```

---

## 🚀 Production Deployment

### Build JAR
```bash
./gradlew shadowJar
```

### Run JAR
```bash
java -jar build/libs/DartsMasters-1.0.0-all.jar
```

### Environment Variables
```bash
PORT=8080  # Override default port
```

---

## 📚 Technologie Stack

- **Ktor** - Kotlin web framework
- **kotlinx.serialization** - JSON serialization
- **Netty** - Async server
- **Logback** - Logging

---

## 💡 Tips

1. **Interactieve Docs**: Bezoek `/api/docs` voor complete documentatie
2. **JSON Pretty Print**: Responses zijn automatisch geformatteerd
3. **Error Handling**: Alle errors hebben een consistent format
4. **CORS**: Enabled voor frontend development

---

## 🔗 Links

- API Root: http://localhost:8080
- Health Check: http://localhost:8080/health
- Documentation: http://localhost:8080/api/docs
- Console App: Run `./gradlew runConsole` voor de originele console demo
