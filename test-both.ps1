$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"; "Content-Type" = "application/json"}

# Try with both id and name
$body = '[{"id": "2b0da731-7d85-4248-a470-b11da20147a9", "name": "user"}]'

try {
    $result = Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/admin/realms/whodas-realm/users/26533875-86b2-4468-80ea-cf0c346b175e/role-mappings/realm' -Headers $headers -Body $body
    Write-Host "SUCCESS with id and name"
} catch {
    Write-Host "FAILED: $($_.Exception.Message)"
}