$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"}

# Try to get a single user from user-storage
try {
    $user = Invoke-RestMethod -Method Get -Uri 'http://localhost:8180/admin/realms/whodas-realm/user-storage/a81a47e5-121c-4d8b-b480-3b6e1029f267/users/8b866682-76f2-1041-9f2e-35cd59e76b93' -Headers $headers
    $user | ConvertTo-Json -Depth 5
} catch {
    Write-Host "FAILED: $($_.Exception.Message)"
}