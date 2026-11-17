$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"}

# List components (user storage providers)
$components = Invoke-RestMethod -Method Get -Uri 'http://localhost:8180/admin/realms/whodas-realm/components?type=org.keycloak.storage.UserStorageProvider' -Headers $headers
$components | ConvertTo-Json -Depth 5