$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"}

# Search all users with that username
$users = Invoke-RestMethod -Method Get -Uri 'http://localhost:8180/admin/realms/whodas-realm/users?username=mario.rossi2' -Headers $headers
$users | ConvertTo-Json -Depth 5