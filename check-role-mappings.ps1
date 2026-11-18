$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"}

# Check current role mappings for mario.rossi2
$roles = Invoke-RestMethod -Method Get -Uri 'http://localhost:8180/admin/realms/whodas-realm/users/d5b6f784-9e4a-4894-9a5e-bd8317de80cc/role-mappings/realm' -Headers $headers
$roles | ConvertTo-Json -Depth 5