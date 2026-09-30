# Keycloak Setup - PowerShell Script
# Cancellazione client esistente e ricreazione con permessi corretti

$KEYCLOAK_URL = "http://localhost:8080"
$ADMIN_USER = "admin"
$ADMIN_PASS = "admin"
$REALM = "whodas-realm"
$CLIENT_ID = "whodas20-client"
$CLIENT_SECRET = "whodas20-key"

Write-Host "Keycloak Setup" -ForegroundColor Cyan
Write-Host "============" -ForegroundColor Cyan

# 1. OTTIENI TOKEN ADMIN
Write-Host "`n[1/4] Getting admin token..." -ForegroundColor Yellow

$tokenBody = "username=$ADMIN_USER&password=$ADMIN_PASS&client_id=admin-cli&grant_type=password"

try {
    $tokenResponse = Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/master/protocol/openid-connect/token" -Method Post -ContentType "application/x-www-form-urlencoded" -Body $tokenBody -ErrorAction SilentlyContinue
    $TOKEN = $tokenResponse.access_token
    Write-Host "OK: Token obtained" -ForegroundColor Green
} catch {
    Write-Host "ERROR: Token failed" -ForegroundColor Red
    exit 1
}

# 2. CANCELLA CLIENT ESISTENTE
Write-Host "`n[2/4] Deleting existing client..." -ForegroundColor Yellow

try {
    $deleteResponse = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM/clients/$CLIENT_ID" -Method Delete -Headers @{Authorization = "Bearer $TOKEN"} -ErrorAction SilentlyContinue
    Write-Host "OK: Client deleted" -ForegroundColor Green
} catch {
    Write-Host "INFO: Client may not exist" -ForegroundColor Green
}

# 3. CREA CLIENT CON PERMESSI CORRETTI
Write-Host "`n[3/4] Creating client..." -ForegroundColor Yellow

$clientBody = '{"clientId": "' + $CLIENT_ID + '", "name": "WHODAS 2.0 Backend", "enabled": true, "clientAuthenticatorType": "client-secret", "secret": "' + $CLIENT_SECRET + '", "standardFlowEnabled": true, "implicitFlowEnabled": false, "serviceAccountsEnabled": false, "directAccessGrantsEnabled": true, "redirectUris": ["http://localhost:4200/*"], "webOrigins": ["http://localhost:4200"], "protocol": "openid-connect", "attributes": {"access.token.lifespan": "3600", "refresh.token.lifespan": "86400"}}'

try {
    $clientResponse = Invoke-RestMethod -Uri "$KEYCLOAK_URL/admin/realms/$REALM/clients" -Method Post -ContentType "application/json" -Body $clientBody -Headers @{Authorization = "Bearer $TOKEN"} -ErrorAction SilentlyContinue
    Write-Host "OK: Client created" -ForegroundColor Green
} catch {
    Write-Host "ERROR: Client creation failed" -ForegroundColor Red
}

# 4. TEST AUTENTICAZIONE
Write-Host "`n[4/4] Testing authentication..." -ForegroundColor Yellow

$authBody = "username=testuser&password=test123&client_id=$CLIENT_ID&grant_type=password"

try {
    $authResponse = Invoke-RestMethod -Uri "$KEYCLOAK_URL/realms/$REALM/protocol/openid-connect/token" -Method Post -ContentType "application/x-www-form-urlencoded" -Body $authBody -ErrorAction SilentlyContinue
    Write-Host "OK: Authentication successful" -ForegroundColor Green
    Write-Host "Token obtained for client $CLIENT_ID" -ForegroundColor Green
} catch {
    Write-Host "ERROR: Authentication failed" -ForegroundColor Red
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Setup Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "`nRealm: $REALM" -ForegroundColor White
Write-Host "Client ID: $CLIENT_ID" -ForegroundColor White
Write-Host "Client Secret: $CLIENT_SECRET" -ForegroundColor White