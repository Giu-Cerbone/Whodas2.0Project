$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"}

# Try sync with importUsers action
try {
    $result = Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/admin/realms/whodas-realm/user-storage/a81a47e5-121c-4d8b-b480-3b6e1029f267/sync?direction=fetch&action=importUsers' -Headers $headers
    Write-Host "importUsers sync: $result"
} catch {
    Write-Host "importUsers FAILED: $($_.Exception.Message)"
}

# Try sync with triggerFullSync again
try {
    $result = Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/admin/realms/whodas-realm/user-storage/a81a47e5-121c-4d8b-b480-3b6e1029f267/sync?direction=fetch&action=triggerFullSync' -Headers $headers
    Write-Host "triggerFullSync: $result"
} catch {
    Write-Host "triggerFullSync FAILED: $($_.Exception.Message)"
}