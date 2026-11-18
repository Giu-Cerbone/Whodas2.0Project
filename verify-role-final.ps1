$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"}

# Check role mappings
$roles = Invoke-RestMethod -Method Get -Uri 'http://localhost:8180/admin/realms/whodas-realm/users/f45530be-dc02-498f-aad6-61621c4a5a62/role-mappings/realm' -Headers $headers
$roles | ConvertTo-Json -Depth 5