$token = (Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/realms/master/protocol/openid-connect/token' -ContentType 'application/x-www-form-urlencoded' -Body 'grant_type=password&client_id=admin-cli&username=admin&password=admin').access_token
$headers = @{Authorization = "Bearer $token"; "Content-Type" = "application/json"}

# Try with role ID on mario.rossi2 - fresh token
$body = '[{"id": "2b0da731-7d85-4248-a470-b11da20147a9"}]'

try {
    $result = Invoke-RestMethod -Method Post -Uri 'http://localhost:8180/admin/realms/whodas-realm/users/d5b6f784-9e4a-4894-9a5e-bd8317de80cc/role-mappings/realm' -Headers $headers -Body $body
    Write-Host "SUCCESS with role ID on mario.rossi2"
} catch {
    Write-Host "FAILED: $($_.Exception.Message)"
    Write-Host "Status: $($_.Exception.Response.StatusCode.value__)"
    Write-Host "Response: $([System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream()).ReadToEnd())"
}