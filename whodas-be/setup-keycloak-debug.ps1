# Keycloak Setup - PowerShell Script with Debug
# Esegui in PowerShell amministratore

$KEYCLOAK_URL = "http://localhost:8080"
$ADMIN_USER = "admin"
$ADMIN_PASS = "admin"
$REALM = "whodas-realm"
$CLIENT_ID = "whodas20-client"
$CLIENT_SECRET = "whodas20-key"

Write-Host "Keycloak Setup" -ForegroundColor Cyan
Write-Host "============" -ForegroundColor Cyan

# 1. OTTIENI TOKEN ADMIN
Write-Host "`n[1/3] Getting admin token..." -ForegroundColor Yellow

$tokenBody = "username=$ADMIN_USER&password=$ADMIN_PASS&client_id=admin-cli&grant_type=password"

try {
    $tokenResponse = Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token" `
        -Method Post `
        -ContentType "application/x-www-form-urlencoded" `
        -Body $tokenBody
    $TOKEN = $tokenResponse.access_token
    Write-Host "OK: Token obtained" -ForegroundColor Green
} catch {
    Write-Host "ERROR: Token failed" -ForegroundColor Red
    exit 1
}

# 2. CREA CLIENT CON DEBUG
Write-Host "`n[2/3] Creating client..." -ForegroundColor Yellow

$clientBody = '{`n    "clientId": "' + $CLIENT_ID + '",`n    "name": "WHODAS 2.0 Backend",`n    "enabled": true,`n    "clientAuthenticatorType": "client-secret",`n    "secret": "' + $CLIENT_SECRET + '",`n    "standardFlowEnabled": true,`n    "implicitFlowEnabled": false,`n    "serviceAccountsEnabled": false,`n    "directAccessGrantsEnabled": true,`n    "redirectUris": ["http://localhost:4200/*"],`n    "webOrigins": ["http://localhost:4200"],`n    "protocol": "openid-connect",`n    "attributes": {`n        "access.token.lifespan": "3600",`n        "refresh.token.lifespan": "86400"`n    }`n}'

Write-Host "Request body:" -ForegroundColor Gray
Write-Host $clientBody -ForegroundColor Gray

try {
    $clientResponse = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM/clients" `
        -Method Post `
        -ContentType "application/json" `
        -Body $clientBody `
        -Headers @{Authorization = "Bearer $TOKEN"}
    Write-Host "OK: Client created" -ForegroundColor Green
} catch {
    Write-Host "ERROR: Client creation failed" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response: $responseBody" -ForegroundColor Red
    } else {
        Write-Host "Response: $($_.Exception.Message)" -ForegroundColor Red
    }
}

# 3. TEST AUTENTICAZIONE
Write-Host "`n[3/3] Testing authentication..." -ForegroundColor Yellow

$authBody = "username=testuser&password=test123&client_id=$CLIENT_ID&grant_type=password"

try {
    $authResponse = Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/$REALM/protocol/openid-connect/token" `
        -Method Post `
        -ContentType "application/x-www-form-urlencoded" `
        -Body $authBody
    Write-Host "OK: Authentication successful" -ForegroundColor Green
    Write-Host "Token obtained for client $CLIENT_ID" -ForegroundColor Green
} catch {
    Write-Host "ERROR: Authentication failed" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response: $responseBody" -ForegroundColor Red
    } else {
        Write-Host "Response: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Setup Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "`nRealm: $REALM" -ForegroundColor White
Write-Host "Client ID: $CLIENT_ID" -ForegroundColor White
Write-Host "Client Secret: $CLIENT_SECRET" -ForegroundColor White