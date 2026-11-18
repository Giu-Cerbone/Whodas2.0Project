$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"}

# List users in user-storage
$users = Invoke-RestMethod -Method Get -Uri 'http://localhost:8180/admin/realms/whodas-realm/user-storage/a81a47e5-121c-4d8b-b480-3b6e1029f267/users' -Headers $headers
$users | ConvertTo-Json -Depth 5