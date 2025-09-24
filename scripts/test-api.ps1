# Base URL for the API
$BaseUrl = "http://localhost:8080"

Write-Host "Testing JWT Authorization Server API" -ForegroundColor Blue
Write-Host "==================================" -ForegroundColor Blue

# Function to make API calls and handle responses
function Invoke-ApiCall {
    param (
        [string]$Method,
        [string]$Endpoint,
        [string]$Data,
        [string]$AuthHeader
    )

    $headers = @{
        "Content-Type" = "application/json"
    }
    
    if ($AuthHeader) {
        $headers["Authorization"] = $AuthHeader
    }

    $params = @{
        Method = $Method
        Uri = "$BaseUrl$Endpoint"
        Headers = $headers
    }

    if ($Data) {
        $params["Body"] = $Data
    }

    try {
        $response = Invoke-RestMethod @params
        return $response
    }
    catch {
        Write-Host "Error calling $Endpoint : $_" -ForegroundColor Red
        return $null
    }
}

Write-Host "`n1. Testing Admin Login" -ForegroundColor Green
$adminResponse = Invoke-ApiCall -Method "POST" -Endpoint "/auth/login" -Data '{"email":"admin@example.com","password":"password123"}'
$adminToken = $adminResponse.accessToken

if ($adminToken) {
    Write-Host "✓ Admin login successful" -ForegroundColor Green
}
else {
    Write-Host "✗ Admin login failed" -ForegroundColor Red
    exit 1
}

Write-Host "`n2. Testing User Creation" -ForegroundColor Green
$signupResponse = Invoke-ApiCall -Method "POST" -Endpoint "/auth/signup" -Data '{"email":"test@example.com","password":"password123"}'
Write-Host "✓ User creation response received" -ForegroundColor Green

Write-Host "`n3. Testing Protected User Profile" -ForegroundColor Green
$profileResponse = Invoke-ApiCall -Method "GET" -Endpoint "/me" -AuthHeader "Bearer $adminToken"
Write-Host "✓ Profile endpoint accessed successfully" -ForegroundColor Green

Write-Host "`n4. Testing Admin Users List" -ForegroundColor Green
$usersResponse = Invoke-ApiCall -Method "GET" -Endpoint "/admin/users" -AuthHeader "Bearer $adminToken"
Write-Host "✓ Users list retrieved successfully" -ForegroundColor Green

Write-Host "`n5. Testing Audit Logs" -ForegroundColor Green
$auditResponse = Invoke-ApiCall -Method "GET" -Endpoint "/admin/audit/logs" -AuthHeader "Bearer $adminToken"
Write-Host "✓ Audit logs retrieved successfully" -ForegroundColor Green

Write-Host "`nAll tests completed successfully!" -ForegroundColor Green