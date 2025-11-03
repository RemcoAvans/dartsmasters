#!/bin/bash

# DartsMaster API Test Script
# Tests all main endpoints

API_URL="http://localhost:8080"
GREEN='\033[0;32m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo "🎯 DartsMaster API Test Script"
echo "================================"
echo ""

# Check if API is running
echo "${BLUE}1. Checking if API is running...${NC}"
HEALTH=$(curl -s -o /dev/null -w "%{http_code}" $API_URL/health)
if [ $HEALTH -eq 200 ]; then
    echo "${GREEN}✓ API is running${NC}"
else
    echo "${RED}✗ API is not running. Start it with: ./gradlew run${NC}"
    exit 1
fi
echo ""

# Create Player 1
echo "${BLUE}2. Creating Player 1: Michael van Gerwen${NC}"
PLAYER1=$(curl -s -X POST $API_URL/api/players \
  -H "Content-Type: application/json" \
  -d '{"name": "Michael van Gerwen", "nickname": "Mighty Mike"}')
PLAYER1_ID=$(echo $PLAYER1 | grep -o '"id":[0-9]*' | grep -o '[0-9]*')
echo "Created Player with ID: $PLAYER1_ID"
echo ""

# Create Player 2
echo "${BLUE}3. Creating Player 2: Peter Wright${NC}"
PLAYER2=$(curl -s -X POST $API_URL/api/players \
  -H "Content-Type: application/json" \
  -d '{"name": "Peter Wright", "nickname": "Snakebite"}')
PLAYER2_ID=$(echo $PLAYER2 | grep -o '"id":[0-9]*' | grep -o '[0-9]*')
echo "Created Player with ID: $PLAYER2_ID"
echo ""

# Create Player 3
echo "${BLUE}4. Creating Player 3: Gerwyn Price${NC}"
PLAYER3=$(curl -s -X POST $API_URL/api/players \
  -H "Content-Type: application/json" \
  -d '{"name": "Gerwyn Price", "nickname": "The Iceman"}')
PLAYER3_ID=$(echo $PLAYER3 | grep -o '"id":[0-9]*' | grep -o '[0-9]*')
echo "Created Player with ID: $PLAYER3_ID"
echo ""

# List all players
echo "${BLUE}5. Listing all players${NC}"
curl -s $API_URL/api/players | python3 -m json.tool || curl -s $API_URL/api/players
echo ""
echo ""

# Create Match
echo "${BLUE}6. Creating match: Player $PLAYER1_ID vs Player $PLAYER2_ID${NC}"
MATCH=$(curl -s -X POST $API_URL/api/matches \
  -H "Content-Type: application/json" \
  -d "{\"player1Id\": $PLAYER1_ID, \"player2Id\": $PLAYER2_ID, \"bestOf\": 5}")
MATCH_ID=$(echo $MATCH | grep -o '"id":[0-9]*' | grep -o '[0-9]*')
echo "Created Match with ID: $MATCH_ID"
echo ""

# Get match details
echo "${BLUE}7. Getting match details${NC}"
curl -s $API_URL/api/matches/$MATCH_ID | python3 -m json.tool || curl -s $API_URL/api/matches/$MATCH_ID
echo ""
echo ""

# Search players
echo "${BLUE}8. Searching for players with 'Wright'${NC}"
curl -s "$API_URL/api/players/search?name=Wright" | python3 -m json.tool || curl -s "$API_URL/api/players/search?name=Wright"
echo ""
echo ""

# Get player statistics
echo "${BLUE}9. Getting statistics for Player $PLAYER1_ID${NC}"
curl -s $API_URL/api/stats/player/$PLAYER1_ID | python3 -m json.tool || curl -s $API_URL/api/stats/player/$PLAYER1_ID
echo ""
echo ""

# Get leaderboard
echo "${BLUE}10. Getting leaderboard${NC}"
curl -s $API_URL/api/stats/leaderboard | python3 -m json.tool || curl -s $API_URL/api/stats/leaderboard
echo ""
echo ""

# Get all matches
echo "${BLUE}11. Getting all matches${NC}"
curl -s $API_URL/api/matches | python3 -m json.tool || curl -s $API_URL/api/matches
echo ""
echo ""

# Get match statistics
echo "${BLUE}12. Getting match statistics${NC}"
curl -s $API_URL/api/stats/matches | python3 -m json.tool || curl -s $API_URL/api/stats/matches
echo ""
echo ""

echo "${GREEN}================================${NC}"
echo "${GREEN}✓ All tests completed!${NC}"
echo ""
echo "View full documentation at: ${BLUE}http://localhost:8080/api/docs${NC}"
