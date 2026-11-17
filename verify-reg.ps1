$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"}

# Check user and role mappings
$users = Invoke-RestMethod -Method Get -Uri 'http://localhost:8180/admin/realms/whodas-realm/users?username=mario.rossi4&exact=true' -Headers $headers
$users | ConvertTo-Json -Depth 5

$roles = Invoke-RestMethod -Method Get -Uri 'http://localhost:8180/admin/realms/whodas-realm/users/($users[0].id)/role-mappings/realm' -Headers $headers
$roles | ConvertTo-Json -Depth 5