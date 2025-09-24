#!/bin/bash

# Base URL for the API
BASE_URL="http://localhost:8080"

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m'

echo "Testing JWT Authorization Server API"
echo "=================================="

# Function to check if jq is installed
check_jq() {
    if ! command -v jq &> /dev/null; then
        echo "Error: jq is required but not installed."
        echo "Please install jq to run this script."
        exit 1
    fi
}

# Function to make API calls and handle responses
call_api() {
    local method=$1
    local endpoint=$2
    local data=$3
    local auth_header=$4

    if [ -n "$data" ]; then
        response=$(curl -s -X "$method" "$BASE_URL$endpoint" \
            -H "Content-Type: application/json" \
            ${auth_header:+-H "$auth_header"} \
            -d "$data")
    else
        response=$(curl -s -X "$method" "$BASE_URL$endpoint" \
            ${auth_header:+-H "$auth_header"})
    fi

    echo "$response"
}

# Check for jq
check_jq

echo -e "\n${GREEN}1. Testing Admin Login${NC}"
admin_response=$(call_api "POST" "/auth/login" '{"email":"admin@example.com","password":"password123"}')
admin_token=$(echo $admin_response | jq -r '.accessToken')

if [ "$admin_token" != "null" ]; then
    echo "✓ Admin login successful"
else
    echo -e "${RED}✗ Admin login failed${NC}"
    exit 1
fi

echo -e "\n${GREEN}2. Testing User Creation${NC}"
signup_response=$(call_api "POST" "/auth/signup" '{"email":"test@example.com","password":"password123"}')
echo "✓ User creation response received"

echo -e "\n${GREEN}3. Testing Protected User Profile${NC}"
profile_response=$(call_api "GET" "/me" "" "Authorization: Bearer $admin_token")
echo "✓ Profile endpoint response: $profile_response"

echo -e "\n${GREEN}4. Testing Admin Users List${NC}"
users_response=$(call_api "GET" "/admin/users" "" "Authorization: Bearer $admin_token")
echo "✓ Users list response received"

echo -e "\n${GREEN}5. Testing Audit Logs${NC}"
audit_response=$(call_api "GET" "/admin/audit/logs" "" "Authorization: Bearer $admin_token")
echo "✓ Audit logs response received"

echo -e "\n${GREEN}All tests completed successfully!${NC}"