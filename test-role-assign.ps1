$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"; "Content-Type" = "application/json"}

# Try with role ID instead of name
$body = '[{"id": "2b0da731-7d85-4248-a470-b11da20147a9", "name": "user"}]'

try {
    $result = Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/admin/realms/whodas-realm/users/d5b6f784-9e4a-4894-9a5e-bd8317de80cc/role-mappings/realm' -Headers $headers -Body $body
    Write-Host "SUCCESS with role ID"
} catch {
    Write-Host "FAILED with role ID: $($_.Exception.Message)"
}

# Try with just the role name (original)
$body2 = '[{"name": "user"}]'
try {
    $result = Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/admin/realms/whodas-realm/users/d5b6f784-9e4a-4894-9a5e-bd8317de80cc/role-mappings/realm' -Headers $headers -Body $body2
    Write-Host "SUCCESS with role name"
} catch {
    Write-Host "FAILED with role name: $($_.Exception.Message)"
}