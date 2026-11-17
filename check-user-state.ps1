$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"}

# Check current state of mario.rossi2
$users = Invoke-RestMethod -Method Get -Uri 'http://localhost:8180/admin/realms/whodas-realm/users?username=mario.rossi2&exact=true' -Headers $headers
$users | ConvertTo-Json -Depth 5