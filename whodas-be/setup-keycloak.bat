@echo off
setlocal enabledelayedexpansion

set KEYCLOAK_URL=http://localhost:8080
set ADMIN_USER=admin
set ADMIN_PASS=admin
set REALM=whodas-realm
set CLIENT_ID=whodas20-client
set CLIENT_SECRET=whodas20-key

echo.
echo ===================================
echo Keycloak Setup
echo ===================================
echo.

echo [1/3] Creating realm '%REALM%'...
echo {"realm":"%REALM%","enabled":true,"displayName":"WHODAS 2.0"} > realm.json
curl.exe -X POST "%KEYCLOAK_URL%/auth/admin/realms" -H "Content-Type: application/json" -d @realm.json -u %ADMIN_USER%:%ADMIN_PASS% 2>nul
if %errorlevel% equ 0 (
  echo [OK] Realm created
) else (
  echo [INFO] Realm may already exist
)
del realm.json

echo.
echo [2/3] Getting admin token...
curl.exe -s -X POST "%KEYCLOAK_URL%/realms/master/protocol/openid-connect/token" -H "Content-Type: application/x-www-form-urlencoded" --data "username=%ADMIN_USER%&password=%ADMIN_PASS%&client_id=admin-cli&grant_type=password" > token.json
for /f "tokens=2 delims={}" %%a in ('type token.json ^| findstr "access_token"') do set "TOKEN=%%a"
if defined TOKEN (
  echo [OK] Token obtained
) else (
  echo [ERROR] Failed to get token
  del token.json
  exit /b 1
)
del token.json

echo.
echo [3/3] Creating client '%CLIENT_ID%'...
echo {"clientId":"%CLIENT_ID%","name":"WHODAS 2.0 Backend","enabled":true,"clientAuthenticatorType":"client-secret","secret":"%CLIENT_SECRET%","standardFlowEnabled":true,"implicitFlowEnabled":false,"serviceAccountsEnabled":false,"directAccessGrantsEnabled":false,"redirectUris":["http://localhost:4200/*"],"webOrigins":["http://localhost:4200"],"protocol":"openid-connect","attributes":{"access.token.lifespan":"3600","refresh.token.lifespan":"86400"},"defaultAccessScopes":["openid","profile","email"],"optionalScopes":["offline_access"]} > client.json
curl.exe -X POST "%KEYCLOAK_URL%/auth/admin/realms/%REALM%/clients" -H "Content-Type: application/json" -H "Authorization: Bearer %TOKEN%" -d @client.json 2>nul
if %errorlevel% equ 0 (
  echo [OK] Client created
) else (
  echo [INFO] Client may already exist
)
del client.json

echo.
echo ===================================
echo Setup Complete!
echo ===================================
echo.
echo Realm: %REALM%
echo Client ID: %CLIENT_ID%
echo Client Secret: %CLIENT_SECRET%