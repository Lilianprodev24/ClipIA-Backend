#!/bin/bash

API_URL="http://localhost:8080"
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "🧪 Testing Remakeit API"
echo "======================="

# Test 1: Health Check
echo -e "\n${YELLOW}Test 1: Health Check${NC}"
http_code=$(curl -s -o /dev/null -w "%{http_code}" $API_URL/health)
if [ "$http_code" -eq 200 ]; then
    echo -e "${GREEN}✓ Health check passed${NC}"
else
    echo -e "${RED}✗ Health check failed (HTTP $http_code)${NC}"
fi

# Test 2: Create User
echo -e "\n${YELLOW}Test 2: Create User${NC}"
response=$(curl -s -X POST $API_URL/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test1@example.com",
    "name": "Test User 1",
    "tier": "CREATEUR"
  }')
if echo "$response" | jq -e '.id' > /dev/null 2>&1; then
    echo -e "${GREEN}✓ User created${NC}"
    echo "$response" | jq .
    USER_ID=$(echo "$response" | jq -r '.id')
else
    echo -e "${RED}✗ User creation failed${NC}"
    echo "$response"
fi

# Test 3: Duplicate Email
echo -e "\n${YELLOW}Test 3: Duplicate Email (should fail)${NC}"
response=$(curl -s -X POST $API_URL/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test1@example.com",
    "name": "Duplicate",
    "tier": "EXPERT"
  }')
if echo "$response" | jq -e '.error' > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Duplicate email rejected${NC}"
else
    echo -e "${RED}✗ Duplicate should have been rejected${NC}"
fi

# Test 4: Get All Users
echo -e "\n${YELLOW}Test 4: Get All Users${NC}"
response=$(curl -s $API_URL/api/v1/users)
count=$(echo "$response" | jq '. | length')
echo -e "${GREEN}✓ Retrieved $count users${NC}"

# Test 5: Get User by ID
echo -e "\n${YELLOW}Test 5: Get User by ID (ID: $USER_ID)${NC}"
response=$(curl -s $API_URL/api/v1/users/$USER_ID)
if echo "$response" | jq -e '.id' > /dev/null 2>&1; then
    echo -e "${GREEN}✓ User retrieved${NC}"
    echo "$response" | jq '{id, email, name, tier, credits}'
else
    echo -e "${RED}✗ Failed to get user${NC}"
    echo "$response"
fi

# Test 6: Get Non-existent User
echo -e "\n${YELLOW}Test 6: Get Non-existent User${NC}"
http_code=$(curl -s -o /dev/null -w "%{http_code}" $API_URL/api/v1/users/99999)
if [ "$http_code" -eq 404 ]; then
    echo -e "${GREEN}✓ Non-existent user handled correctly${NC}"
else
    echo -e "${RED}✗ Should return 404, got $http_code${NC}"
fi

# Test 7: Update User
echo -e "\n${YELLOW}Test 7: Update User${NC}"
response=$(curl -s -X PUT $API_URL/api/v1/users/$USER_ID \
  -H "Content-Type: application/json" \
  -d '{
    "tier": "PROFESSIONNEL",
    "name": "Updated Name"
  }')
if echo "$response" | jq -e '.tier' > /dev/null 2>&1; then
    tier=$(echo "$response" | jq -r '.tier')
    echo -e "${GREEN}✓ User updated to tier: $tier${NC}"
else
    echo -e "${RED}✗ Failed to update user${NC}"
    echo "$response"
fi

# Test 8: Create Video
echo -e "\n${YELLOW}Test 8: Create Video${NC}"
response=$(curl -s -X POST $API_URL/api/v1/videos \
  -H "Content-Type: application/json" \
  -d "{
    \"userId\": $USER_ID,
    \"title\": \"Test Video 1\",
    \"ytUrl\": \"https://youtube.com/watch?v=test123\",
    \"durationSeconds\": 60
  }")
if echo "$response" | jq -e '.id' > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Video created${NC}"
    VIDEO_ID=$(echo "$response" | jq -r '.id')
    echo "$response" | jq '{id, userId, title, status}'
else
    echo -e "${RED}✗ Failed to create video${NC}"
    echo "$response"
fi

# Test 9: Invalid User Video
echo -e "\n${YELLOW}Test 9: Create Video with invalid user${NC}"
response=$(curl -s -X POST $API_URL/api/v1/videos \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 99999,
    "title": "Invalid",
    "ytUrl": "https://youtube.com/watch?v=test",
    "durationSeconds": 30
  }')
if echo "$response" | jq -e '.error' > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Invalid userId rejected${NC}"
else
    echo -e "${RED}✗ Should reject invalid userId${NC}"
fi

# Test 10: Get Videos by User
echo -e "\n${YELLOW}Test 10: Get Videos by User${NC}"
response=$(curl -s "$API_URL/api/v1/videos?userId=$USER_ID")
count=$(echo "$response" | jq '. | length')
echo -e "${GREEN}✓ Retrieved $count videos for user${NC}"

# Test 11: Get User with Videos
echo -e "\n${YELLOW}Test 11: Get User with Videos${NC}"
response=$(curl -s $API_URL/api/v1/users/$USER_ID/videos)
if echo "$response" | jq -e '.videos' > /dev/null 2>&1; then
    video_count=$(echo "$response" | jq '.videos | length')
    echo -e "${GREEN}✓ User has $video_count videos${NC}"
else
    echo -e "${RED}✗ Failed to get user with videos${NC}"
fi

# Test 12: Update Video
echo -e "\n${YELLOW}Test 12: Update Video Status${NC}"
response=$(curl -s -X PUT $API_URL/api/v1/videos/$VIDEO_ID \
  -H "Content-Type: application/json" \
  -d '{
    "status": "completed",
    "outputUrl": "https://cdn.example.com/video.mp4"
  }')
if echo "$response" | jq -e '.status' > /dev/null 2>&1; then
    status=$(echo "$response" | jq -r '.status')
    echo -e "${GREEN}✓ Video updated to: $status${NC}"
else
    echo -e "${RED}✗ Failed to update video${NC}"
fi

# Test 13: Create Multiple Videos
echo -e "\n${YELLOW}Test 13: Create Multiple Videos${NC}"
for i in {2..5}; do
    curl -s -X POST $API_URL/api/v1/videos \
      -H "Content-Type: application/json" \
      -d "{
        \"userId\": $USER_ID,
        \"title\": \"Test Video $i\",
        \"ytUrl\": \"https://youtube.com/watch?v=test$i\",
        \"durationSeconds\": $((30 + i * 10))
      }" > /dev/null
done
echo -e "${GREEN}✓ Created 4 additional videos${NC}"

# Test 14: Get All Videos
echo -e "\n${YELLOW}Test 14: Get All Videos${NC}"
response=$(curl -s $API_URL/api/v1/videos)
count=$(echo "$response" | jq '. | length')
echo -e "${GREEN}✓ Total videos: $count${NC}"

# Test 15: Delete Video
echo -e "\n${YELLOW}Test 15: Delete Video${NC}"
http_code=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE $API_URL/api/v1/videos/$VIDEO_ID)
if [ "$http_code" -eq 204 ]; then
    echo -e "${GREEN}✓ Video deleted${NC}"
else
    echo -e "${RED}✗ Failed to delete video (HTTP $http_code)${NC}"
fi

# Test 16: Verify Deletion
echo -e "\n${YELLOW}Test 16: Verify Video Deletion${NC}"
http_code=$(curl -s -o /dev/null -w "%{http_code}" $API_URL/api/v1/videos/$VIDEO_ID)
if [ "$http_code" -eq 404 ]; then
    echo -e "${GREEN}✓ Video correctly deleted${NC}"
else
    echo -e "${RED}✗ Video should not exist (HTTP $http_code)${NC}"
fi

# Test 17: Delete User
echo -e "\n${YELLOW}Test 17: Delete User (cascade)${NC}"
http_code=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE $API_URL/api/v1/users/$USER_ID)
if [ "$http_code" -eq 204 ]; then
    echo -e "${GREEN}✓ User deleted${NC}"
else
    echo -e "${RED}✗ Failed to delete user (HTTP $http_code)${NC}"
fi

# Test 18: Verify User Deletion
echo -e "\n${YELLOW}Test 18: Verify User Deletion${NC}"
http_code=$(curl -s -o /dev/null -w "%{http_code}" $API_URL/api/v1/users/$USER_ID)
if [ "$http_code" -eq 404 ]; then
    echo -e "${GREEN}✓ User correctly deleted${NC}"
else
    echo -e "${RED}✗ User should not exist (HTTP $http_code)${NC}"
fi

# Test 19: Verify Cascade
echo -e "\n${YELLOW}Test 19: Verify Cascade Delete${NC}"
response=$(curl -s $API_URL/api/v1/videos)
remaining=$(echo "$response" | jq '. | length')
if [ "$remaining" -eq 0 ]; then
    echo -e "${GREEN}✓ All videos cascade deleted${NC}"
else
    echo -e "${YELLOW}⚠ Remaining videos: $remaining${NC}"
fi

echo -e "\n${GREEN}======================="
echo "✅ Tests completed!"
echo "=======================${NC}"
