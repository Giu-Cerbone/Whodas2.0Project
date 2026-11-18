$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"; "Content-Type" = "application/json"}
$body = '[{"name": "user"}]'

# Try with Keycloak internal ID
try {
    $result = Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/admin/realms/whodas-realm/user-storage/a81a47e5-121c-4d8b-b480-3b6e1029f267/users/d5b6f784-9e4a-4894-9a5e-bd8317de80cc/role-mappings/realm' -Headers $headers -Body $body
    Write-Host "SUCCESS with internal ID"
} catch {
    Write-Host "FAILED with internal ID: $($_.Exception.Message)"
}

# Try with LDAP_ID
try {
    $result = Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/admin/realms/whodas-realm/user-storage/a81a47e5-121c-4d8b-b480-3b6e1029f267/users/8b866682-76f2-1041-9f2e-35cd59e76b93/role-mappings/realm' -Headers $headers -Body $body
    Write-Host "SUCCESS with LDAP_ID"
} catch {
    Write-Host "FAILED with LDAP_ID: $($_.Exception.Message)"
}