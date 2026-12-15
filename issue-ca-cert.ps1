param(
    [string]$Domain = "localhost",
    [string[]]$AdditionalSans = @(),
    [int]$ValidityDays = 365,
    [string]$SslDir = "whodas-fe/ssl",
    [string]$CertBaseName = "whodas-fe",
    [switch]$InstallRootCA,
    [switch]$ReloadFrontend
)

$ErrorActionPreference = "Stop"

$rootDir = $PSScriptRoot
$beDir = Join-Path $rootDir "whodas-be"
$sslDir = Join-Path $rootDir $SslDir
$caContainer = "whodas-ca"
$feContainer = "whodas-fe-standalone"

function Invoke-Native {
    param([string]$Exe, [string[]]$Arguments)
    & $Exe @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "Comando fallito ($Exe $($Arguments -join ' ')): exit code $LASTEXITCODE"
    }
}

$composeArgs = @("-f", (Join-Path $beDir "docker-compose.yml"))
$beEnv = Join-Path $beDir ".env"
$rootEnv = Join-Path $rootDir ".env"
if (Test-Path -LiteralPath $beEnv) {
    $composeArgs = @("--env-file", $beEnv) + $composeArgs
} elseif (Test-Path -LiteralPath $rootEnv) {
    $composeArgs = @("--env-file", $rootEnv) + $composeArgs
}

Write-Host "Avvio container CA (whodas-be, servizio 'ca')..."
Invoke-Native "docker" (@("compose") + $composeArgs + @("up", "-d", "ca"))

Write-Host "Attesa CA pronta su https://localhost:9000/health ..."
$ready = $false
for ($i = 0; $i -lt 30; $i++) {
    & docker exec $caContainer wget --no-check-certificate -qO- https://localhost:9000/health *> $null
    if ($LASTEXITCODE -eq 0) { $ready = $true; break }
    Start-Sleep -Seconds 2
}
if (-not $ready) {
    throw "CA non pronta dopo 60s. Controlla i log: docker logs $caContainer"
}

$sans = @($Domain) + $AdditionalSans
$createArgs = @(
    "exec", $caContainer, "step", "certificate", "create",
    "--profile", "leaf",
    "--ca", "/home/step/certs/intermediate_ca.crt",
    "--ca-key", "/home/step/secrets/intermediate_ca_key",
    "--ca-password-file", "/home/step/secrets/password",
    "--kty", "RSA", "--size", "2048",
    "--not-after", "$(($ValidityDays * 24))h",
    "--no-password", "--insecure",
    "--bundle", "--force"
)
foreach ($san in $sans) {
    $createArgs += @("--san", $san)
}
$createArgs += @($Domain, "/tmp/${CertBaseName}.crt", "/tmp/${CertBaseName}.key")

Write-Host "Emissione certificato per: $($sans -join ', ') (validita' $ValidityDays giorni)..."
Invoke-Native "docker" $createArgs

New-Item -ItemType Directory -Path $sslDir -Force | Out-Null
$certFile = Join-Path $sslDir "${CertBaseName}.crt"
$keyFile = Join-Path $sslDir "${CertBaseName}.key"
$rootCaFile = Join-Path $sslDir "whodas-ca-root.crt"

Invoke-Native "docker" @("cp", "${caContainer}:/tmp/${CertBaseName}.crt", $certFile)
Invoke-Native "docker" @("cp", "${caContainer}:/tmp/${CertBaseName}.key", $keyFile)
Invoke-Native "docker" @("cp", "${caContainer}:/home/step/certs/root_ca.crt", $rootCaFile)

if (Get-Command openssl -ErrorAction SilentlyContinue) {
    Write-Host "Verifica catena e SAN:"
    & openssl x509 -in $certFile -noout -subject -issuer -dates -ext subjectAltName
    $intermediateFile = Join-Path $env:TEMP "whodas-ca-intermediate.crt"
    Invoke-Native "docker" @("cp", "${caContainer}:/home/step/certs/intermediate_ca.crt", $intermediateFile)
    & openssl verify -CAfile $rootCaFile -untrusted $intermediateFile $certFile
    if ($LASTEXITCODE -ne 0) { throw "Verifica catena fallita" }
}

if ($InstallRootCA) {
    $isAdmin = ([Security.Principal.WindowsPrincipal][Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
    if (-not $isAdmin) {
        throw "InstallRootCA richiede PowerShell come amministratore."
    }
    Import-Certificate -FilePath $rootCaFile -CertStoreLocation "Cert:\LocalMachine\Root" | Out-Null
    Write-Host "Root CA installata in Cert:\LocalMachine\Root (Chrome/Edge la usano subito; Firefox usa il proprio archivio: installarla da Impostazioni > Privacy e sicurezza > Certificati)."
}

if ($ReloadFrontend) {
    $feRunning = & docker ps -q -f "name=$feContainer"
    if ($feRunning) {
        & docker exec $feContainer nginx -s reload
        if ($LASTEXITCODE -eq 0) {
            Write-Host "Frontend ricaricato (nginx -s reload): nuovo certificato attivo."
        } else {
            Invoke-Native "docker" @("restart", $feContainer)
            Write-Host "Frontend riavviato: nuovo certificato attivo."
        }
    } else {
        Write-Host "Frontend non in esecuzione: avvialo con docker compose in whodas-fe."
    }
}

Write-Host ""
Write-Host "Certificato installato:"
Write-Host "  $certFile"
Write-Host "  $keyFile"
Write-Host "Root CA da distribuire/installare sui PC client:"
Write-Host "  $rootCaFile"
Write-Host "Senza la root CA installata il browser mostrera' 'certificato non valido'."
