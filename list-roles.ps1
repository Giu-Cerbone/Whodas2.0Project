$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"}

# List realm roles
$roles = Invoke-RestMethod -Method Get -Uri 'http://localhost:8180/admin/realms/whodas-realm/roles' -Headers $headers
$roles | ConvertTo-Json -Depth 3