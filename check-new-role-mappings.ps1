$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"; "Content-Type" = "application/json"}

# Check role mappings for new user mario.rossi3
$roles = Invoke-RestMethod -Method Get -Uri 'http://localhost:8180/admin/realms/whodas-realm/users/26533875-86b2-4468-80ea-cf0c346b175e/role-mappings/realm' -Headers $headers
$roles | ConvertTo-Json -Depth 5