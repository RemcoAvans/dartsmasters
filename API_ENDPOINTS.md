# DartsMaster API - Complete Endpoint Overview

## 🌐 Base URL
```
http://localhost:8080
```

---

## 📋 Quick Reference

| Category | Endpoints | Description |
|----------|-----------|-------------|
| **System** | 2 endpoints | Health check, root info |
| **Players** | 6 endpoints | CRUD + search |
| **Matches** | 6 endpoints | CRUD + filtering |
| **Statistics** | 5 endpoints | Player stats, leaderboards |
| **Total** | **19 endpoints** | Complete REST API |

---

## 🔧 System Endpoints

### Root
```http
GET /
```
Returns API information and available endpoints.

### Health Check
```http
GET /health
```
Returns service health status.

**Response:**
```json
{
  "status": "UP",
  "service": "DartsMaster API",
  "timestamp": 1234567890
}
```

### API Documentation
```http
GET /api/docs
```
Returns interactive HTML documentation.

---

## 👤 Player Endpoints

### 1. List All Players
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
      "averageScore": 95.5
    }
  ]
}
```

### 2. Get Single Player
```http
GET /api/players/{id}
```

**Parameters:**
- `id` (path, integer, required) - Player ID

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "Michael van Gerwen",
    "nickname": "Mighty Mike",
    "averageScore": 95.5
  }
}
```

### 3. Create Player
```http
POST /api/players
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "Michael van Gerwen",
  "nickname": "Mighty Mike"
}
```

**Response:** `201 Created`
```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "Michael van Gerwen",
    "nickname": "Mighty Mike",
    "averageScore": 0.0
  },
  "message": "Player created successfully"
}
```

### 4. Update Player
```http
PUT /api/players/{id}
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "Updated Name",
  "nickname": "New Nickname"
}
```

**Response:**
```json
{
  "success": true,
  "data": { ... },
  "message": "Player updated successfully"
}
```

### 5. Delete Player
```http
DELETE /api/players/{id}
```

**Response:**
```json
{
  "success": true,
  "message": "Player deleted successfully"
}
```

### 6. Search Players
```http
GET /api/players/search?name={query}
```

**Query Parameters:**
- `name` (string, required) - Search query (case-insensitive)

**Response:**
```json
{
  "success": true,
  "data": [ ... ]
}
```

---

## 🎲 Match Endpoints

### 1. List All Matches
```http
GET /api/matches
```

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "player1": { ... },
      "player2": { ... },
      "bestOf": 5,
      "winnerId": 1,
      "isFinished": true,
      "score": {
        "player1Wins": 3,
        "player2Wins": 1
      },
      "legs": [ ... ]
    }
  ]
}
```

### 2. Get Single Match
```http
GET /api/matches/{id}
```

**Parameters:**
- `id` (path, integer, required) - Match ID

### 3. Create Match
```http
POST /api/matches
Content-Type: application/json
```

**Request Body:**
```json
{
  "player1Id": 1,
  "player2Id": 2,
  "bestOf": 5
}
```

**Validation:**
- `bestOf` must be positive and odd (1, 3, 5, 7, etc.)
- `player1Id` and `player2Id` must be different
- Both players must exist

**Response:** `201 Created`

### 4. Get Finished Matches
```http
GET /api/matches/finished
```

Returns only matches that have a winner.

### 5. Get Pending Matches
```http
GET /api/matches/pending
```

Returns only matches that are still in progress.

### 6. Get Player's Matches
```http
GET /api/matches/player/{playerId}
```

**Parameters:**
- `playerId` (path, integer, required) - Player ID

Returns all matches where the player participated.

---

## 📊 Statistics Endpoints

### 1. Get Player Statistics
```http
GET /api/stats/player/{id}
```

**Parameters:**
- `id` (path, integer, required) - Player ID

**Response:**
```json
{
  "success": true,
  "data": {
    "player": { ... },
    "matchesPlayed": 10,
    "matchesWon": 7,
    "legsWon": 21,
    "average": 95.5,
    "highestCheckout": 170,
    "winRate": 70.0
  }
}
```

**Fields:**
- `matchesPlayed` - Total matches played
- `matchesWon` - Total matches won
- `legsWon` - Total legs won
- `average` - Average score per visit
- `highestCheckout` - Highest single visit score
- `winRate` - Win percentage (0-100)

### 2. Get All Player Statistics
```http
GET /api/stats/players
```

Returns statistics for all players in the system.

### 3. Get Top Players
```http
GET /api/stats/top?count={n}&sortBy={field}
```

**Query Parameters:**
- `count` (integer, optional, default: 10) - Number of players to return
- `sortBy` (string, optional, default: "winRate") - Sort field

**Sort Options:**
- `average` - Sort by average score
- `winRate` - Sort by win percentage
- `matchesWon` - Sort by total wins
- `highestCheckout` - Sort by highest checkout

**Example:**
```bash
# Top 5 players by average
GET /api/stats/top?count=5&sortBy=average

# Top 10 players by win rate (default)
GET /api/stats/top
```

### 4. Get Match Statistics
```http
GET /api/stats/matches
```

**Response:**
```json
{
  "success": true,
  "data": {
    "totalMatches": 25,
    "finishedMatches": 20,
    "totalLegs": 87,
    "averageLegsPerMatch": 4.35,
    "longestMatch": 7,
    "shortestMatch": 3
  }
}
```

### 5. Get Leaderboard
```http
GET /api/stats/leaderboard
```

Returns all players sorted by win rate (descending).

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "player": { ... },
      "matchesPlayed": 15,
      "matchesWon": 12,
      "winRate": 80.0,
      ...
    },
    ...
  ]
}
```

---

## 📝 Request/Response Examples

### Complete Workflow Example

#### 1. Create Players
```bash
# Create Player 1
curl -X POST http://localhost:8080/api/players \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Michael van Gerwen",
    "nickname": "Mighty Mike"
  }'

# Create Player 2
curl -X POST http://localhost:8080/api/players \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Peter Wright",
    "nickname": "Snakebite"
  }'
```

#### 2. Create Match
```bash
curl -X POST http://localhost:8080/api/matches \
  -H "Content-Type: application/json" \
  -d '{
    "player1Id": 1,
    "player2Id": 2,
    "bestOf": 5
  }'
```

#### 3. View Match
```bash
curl http://localhost:8080/api/matches/1
```

#### 4. Get Statistics
```bash
# Player stats
curl http://localhost:8080/api/stats/player/1

# Leaderboard
curl http://localhost:8080/api/stats/leaderboard

# Top 5 by average
curl http://localhost:8080/api/stats/top?count=5&sortBy=average
```

---

## ❌ Error Responses

All errors return a consistent format:

```json
{
  "error": "ERROR_CODE",
  "message": "Human readable error message"
}
```

### Common HTTP Status Codes

| Code | Meaning | When |
|------|---------|------|
| 200 | OK | Successful GET/PUT/DELETE |
| 201 | Created | Successful POST |
| 400 | Bad Request | Invalid input |
| 404 | Not Found | Resource doesn't exist |
| 500 | Internal Error | Server error |

### Common Error Codes

| Code | Description |
|------|-------------|
| `INVALID_ID` | Invalid or missing ID parameter |
| `NOT_FOUND` | Requested resource not found |
| `INVALID_NAME` | Player name is blank |
| `INVALID_REQUEST` | Request body is invalid |
| `CREATE_FAILED` | Failed to create resource |
| `UPDATE_FAILED` | Failed to update resource |
| `INVALID_BEST_OF` | BestOf must be positive and odd |

### Example Error
```json
{
  "error": "NOT_FOUND",
  "message": "Player not found"
}
```

---

## 🧪 Testing Tools

### cURL Examples
```bash
# List players
curl http://localhost:8080/api/players

# Create player
curl -X POST http://localhost:8080/api/players \
  -H "Content-Type: application/json" \
  -d '{"name": "Test Player"}'

# Update player
curl -X PUT http://localhost:8080/api/players/1 \
  -H "Content-Type: application/json" \
  -d '{"name": "Updated Name"}'

# Delete player
curl -X DELETE http://localhost:8080/api/players/1
```

### HTTPie Examples
```bash
# List players
http :8080/api/players

# Create player
http POST :8080/api/players name="Test Player"

# Update player
http PUT :8080/api/players/1 name="Updated Name"

# Delete player
http DELETE :8080/api/players/1
```

### Browser
```
# Open in browser for HTML docs
http://localhost:8080/api/docs

# JSON endpoints work in browser too
http://localhost:8080/api/players
```

---

## 🔐 Authentication

Currently **no authentication** is required. This is suitable for development/demo purposes.

For production, consider adding:
- JWT tokens
- API keys
- OAuth2

---

## 📈 Rate Limiting

Currently **no rate limiting** is implemented.

---

## 🌍 CORS

CORS is **enabled for all origins** during development.

Production should restrict to specific domains:
```kotlin
install(CORS) {
    allowHost("yourdomain.com")
}
```

---

## 📚 Related Documentation

- [API Guide](API_GUIDE.md) - Detailed guide
- [README](README.md) - Project overview
- [CONCEPTS](CONCEPTS.md) - Technical concepts
