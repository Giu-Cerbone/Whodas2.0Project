#!/usr/bin/env pwsh
<#
.SYNOPSIS
    Migra tutti i container Whodas2.0 da Docker Desktop (Windows) a Oracle Cloud (Oracle Linux 9)
.DESCRIPTION
    1. Ferma tutti i container locali
    2. Committa i servizi custom (build locali) in immagini nominate
    3. Salva tutte le immagini in un archivio tar compresso
    4. Copia file di configurazione necessari
    5. Trasferisce tutto via SCP sull'istanza Oracle Cloud
.PARAMETER OracleIp
    Indirizzo IP pubblico dell'istanza Oracle Cloud
.PARAMETER OracleUser
    Utente SSH (default: opc per Oracle Linux)
.PARAMETER SshKeyPath
    Percorso della chiave privata SSH (es. C:\Users\TuoUser\.ssh\id_rsa)
.PARAMETER RemotePath
    Percorso remoto dove caricare i file (default: /home/opc/whodas-migration)
.EXAMPLE
    .\migrate-local.ps1 -OracleIp "129.146.xxx.xxx" -SshKeyPath "C:\Users\G.Cerbone\.ssh\id_rsa"
#>

param(
    [Parameter(Mandatory=$true)]
    [string]$OracleIp,

    [string]$OracleUser = "opc",

    [Parameter(Mandatory=$true)]
    [string]$SshKeyPath,

    [string]$RemotePath = "/home/opc/whodas-migration"
)

$ErrorActionPreference = "Stop"
$projectRoot = "C:\Progetti_Lavoro\Personali\Whodas2.0Project"
$beDir = "$projectRoot\whodas-be"
$feDir = "$projectRoot\whodas-fe"
$tempDir = "$env:TEMP\whodas-migration-$(Get-Date -Format 'yyyyMMdd-HHmmss')"
$archiveName = "whodas-images.tar"
$localArchive = "$tempDir\$archiveName"

Write-Host "=== Whodas2.0 Migration to Oracle Cloud ===" -ForegroundColor Cyan
Write-Host "Project: $projectRoot"
Write-Host "Target: ${OracleUser}@${OracleIp}:${RemotePath}"
Write-Host "Temp dir: $tempDir"
Write-Host ""

# 1. Verifica prerequisiti
Write-Host "[1/8] Verifica prerequisiti..." -ForegroundColor Yellow
if (-not (Test-Path $SshKeyPath)) {
    throw "Chiave SSH non trovata: $SshKeyPath"
}
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    throw "Docker CLI non trovato nel PATH"
}
if (-not (Get-Command scp -ErrorAction SilentlyContinue)) {
    throw "SCP non trovato. Installa OpenSSH Client (Windows Features)"
}
Write-Host "  OK" -ForegroundColor Green

# 2. Crea directory temporanea
Write-Host "[2/8] Creazione directory temporanea..." -ForegroundColor Yellow
New-Item -ItemType Directory -Path $tempDir -Force | Out-Null
New-Item -ItemType Directory -Path "$tempDir\config" -Force | Out-Null
New-Item -ItemType Directory -Path "$tempDir\config\ldap" -Force | Out-Null
New-Item -ItemType Directory -Path "$tempDir\config\DLLDB" -Force | Out-Null
New-Item -ItemType Directory -Path "$tempDir\config\whodas-gateway" -Force | Out-Null

# 3. Ferma tutti i container
Write-Host "[3/8] Arresto container locali..." -ForegroundColor Yellow
$containers = @(
    "whodas-fe-standalone",
    "whodas-user-service",
    "whodas-mailserver",
    "whodas-gateway",
    "whodas-document-service",
    "whodas-questionnaire-service",
    "whodas-certificate-service",
    "whodas-assessment-service",
    "whodas-notification-service",
    "whodas-patient-service",
    "whodas-ldap",
    "whodas-keycloak",
    "whodas-keycloak-db",
    "whodas-db"
)
foreach ($c in $containers) {
    if (docker ps -a --format "{{.Names}}" | Select-String -Pattern "^$c$") {
        Write-Host "  Stopping $c..."
        docker stop $c -t 30 2>$null
        if (-not $?) { docker stop $c 2>$null }
        Write-Host "  Stopped $c" -ForegroundColor Green
    }
}
Write-Host "  Tutti i container fermati" -ForegroundColor Green

# 4. Commit servizi custom (build locali) in immagini nominate
Write-Host "[4/8] Commit servizi custom in immagini..." -ForegroundColor Yellow
$customServices = @{
    "whodas-patient-service"       = "whodas/patient-service:latest"
    "whodas-questionnaire-service" = "whodas/questionnaire-service:latest"
    "whodas-assessment-service"    = "whodas/assessment-service:latest"
    "whodas-certificate-service"   = "whodas/certificate-service:latest"
    "whodas-document-service"      = "whodas/document-service:latest"
    "whodas-notification-service"  = "whodas/notification-service:latest"
    "whodas-user-service"          = "whodas/user-service:latest"
    "whodas-gateway"               = "whodas/gateway:latest"
    "whodas-fe-standalone"         = "whodas/frontend:latest"
}
foreach ($container in $customServices.Keys) {
    $image = $customServices[$container]
    if (docker ps -a --format "{{.Names}}" | Select-String -Pattern "^$container$") {
        Write-Host "  Commit $container -> $image"
        docker commit $container $image
        Write-Host "  Done" -ForegroundColor Green
    }
}

# 5. Lista tutte le immagini da salvare
Write-Host "[5/8] Preparazione lista immagini..." -ForegroundColor Yellow
$imagesToSave = @(
    "whodas/patient-service:latest",
    "whodas/questionnaire-service:latest",
    "whodas/assessment-service:latest",
    "whodas/certificate-service:latest",
    "whodas/document-service:latest",
    "whodas/notification-service:latest",
    "whodas/user-service:latest",
    "whodas/gateway:latest",
    "whodas/frontend:latest",
    "postgres:16-alpine",
    "quay.io/keycloak/keycloak:23.0.7",
    "osixia/openldap:1.5.0",
    "mailserver/docker-mailserver:latest",
    "node:20-alpine"
)

# Verifica che esistano localmente
$missingImages = @()
foreach ($img in $imagesToSave) {
    if (-not (docker images --format "{{.Repository}}:{{.Tag}}" | Select-String -Pattern "^$img$")) {
        $missingImages += $img
    }
}
if ($missingImages.Count -gt 0) {
    Write-Host "  ATTENZIONE: Immagini mancanti in locale (verranno pullate su Oracle Cloud):" -ForegroundColor Yellow
    $missingImages | ForEach-Object { Write-Host "    $_" }
}

# 6. Salva immagini in archivio tar
Write-Host "[6/8] Salvataggio immagini in $localArchive..." -ForegroundColor Yellow
Write-Host "  Questo potrebbe richiedere diversi minuti..." -ForegroundColor Gray

# Filtra solo immagini che esistono localmente
$existingImages = @()
foreach ($img in $imagesToSave) {
    if (docker images --format "{{.Repository}}:{{.Tag}}" | Select-String -Pattern "^$img$") {
        $existingImages += $img
    } else {
        Write-Host "  Saltando (non presente in locale): $img" -ForegroundColor Yellow
    }
}

docker save -o $localArchive $existingImages
$sizeMB = [math]::Round((Get-Item $localArchive).Length / 1MB, 1)
Write-Host "  Archivio creato: $sizeMB MB" -ForegroundColor Green

# 7. Copia file di configurazione
Write-Host "[7/8] Copia file di configurazione..." -ForegroundColor Yellow
Copy-Item "$beDir\docker-compose.yml" "$tempDir\config\docker-compose.yml" -Force
Copy-Item "$beDir\keycloak-realm.json" "$tempDir\config\" -Force
Copy-Item "$beDir\setup-keycloak.js" "$tempDir\config\" -Force
Copy-Item "$beDir\ldap\bootstrap.ldif" "$tempDir\config\ldap\" -Force
Copy-Item "$beDir\DLLDB\*" "$tempDir\config\DLLDB\" -Force -Recurse -ErrorAction SilentlyContinue
Copy-Item "$beDir\whodas-gateway\src\main\resources\application.yml" "$tempDir\config\whodas-gateway\" -Force -ErrorAction SilentlyContinue
Copy-Item "$feDir\docker-compose.yml" "$tempDir\config\docker-compose.fe.yml" -Force

# Crea docker-compose.prod.yml per Oracle Cloud
$prodCompose = @"
services:
  # PostgreSQL database
  db:
    image: postgres:16-alpine
    container_name: whodas-db
    environment:
      POSTGRES_USER: \${DB_USERNAME:-postgres}
      POSTGRES_PASSWORD: \${DB_PASSWORD:-postgres}
      POSTGRES_DB: \${DB_NAME:-whodas}
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./DLLDB:/docker-entrypoint-initdb.d
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
      interval: 5s
      timeout: 5s
      retries: 10

  # Mail Server (docker-mailserver)
  mailserver:
    image: docker.io/mailserver/docker-mailserver:latest
    container_name: whodas-mailserver
    hostname: mail.whodas.local
    domainname: whodas.local
    environment:
      - ENABLE_POSTFIX=1
      - ENABLE_SASL=1
      - ENABLE_POP3=0
      - ENABLE_IMAP=0
      - ENABLE_LDAP=0
      - ENABLE_CLAMAV=0
      - ENABLE_RSPAMD=0
      - ENABLE_FAIL2BAN=0
      - ENABLE_POSTGREY=0
      - OVERRIDE_HOSTNAME=mail.whodas.local
      - POSTFIX_INET_PROTOCOLS=ipv4
      - SMTP_ONLY=1
      - POSTFIX_MYNETWORKS=172.0.0.0/8,10.0.0.0/8,192.168.0.0/16
      - POSTFIX_RELAY_HOST=[smtp-mail.outlook.com]
      - POSTFIX_RELAY_PORT=587
      - POSTFIX_SMTP_TLS_SECURITY_LEVEL=encrypt
      - POSTFIX_SMTP_SASL_AUTH_ENABLE=yes
      - POSTFIX_SMTP_SASL_PASSWORD_MAPS=hash:/etc/postfix/sasl_passwd
      - POSTFIX_SMTP_SASL_SECURITY_OPTIONS=noanonymous
      - POSTFIX_SMTP_TLS_CA_FILE=/etc/ssl/certs/ca-certificates.crt
      - SASL_PASSWD=${SASL_PASSWD}
    ports:
      - "25:25"
      - "587:587"
    volumes:
      - mailserver_data:/var/mail
      - mailserver_logs:/var/log/mail
      - mailserver_config:/etc/dms
    cap_add:
      - NET_ADMIN
      - SYS_RESOURCE
      - CAP_DAC_OVERRIDE
    restart: unless-stopped
    healthcheck:
      test: ["CMD-SHELL", "nc -z localhost 25"]
      interval: 30s
      timeout: 10s
      retries: 5
      start_period: 60s

  # Patient Service
  patient-service:
    image: whodas/patient-service:latest
    container_name: whodas-patient-service
    environment:
      - DB_HOST=db
      - DB_PORT=5432
      - DB_NAME=\${DB_NAME:-whodas}
      - DB_USERNAME=\${DB_USERNAME:-postgres}
      - DB_PASSWORD=\${DB_PASSWORD:-postgres}
      - SERVER_PORT=7002
      - LOG_PATH=/app/logs
    ports:
      - "7002:7002"
    volumes:
      - ./logs:/app/logs
    depends_on:
      db:
        condition: service_healthy
    restart: unless-stopped

  # Questionnaire Service
  questionnaire-service:
    image: whodas/questionnaire-service:latest
    container_name: whodas-questionnaire-service
    environment:
      - DB_HOST=db
      - DB_PORT=5432
      - DB_NAME=\${DB_NAME:-whodas}
      - DB_USERNAME=\${DB_USERNAME:-postgres}
      - DB_PASSWORD=\${DB_PASSWORD:-postgres}
      - SERVER_PORT=7003
      - LOG_PATH=/app/logs
    ports:
      - "7003:7003"
    volumes:
      - ./logs:/app/logs
    depends_on:
      db:
        condition: service_healthy
    restart: unless-stopped

  # Assessment Service
  assessment-service:
    image: whodas/assessment-service:latest
    container_name: whodas-assessment-service
    environment:
      - DB_HOST=db
      - DB_PORT=5432
      - DB_NAME=\${DB_NAME:-whodas}
      - DB_USERNAME=\${DB_USERNAME:-postgres}
      - DB_PASSWORD=\${DB_PASSWORD:-postgres}
      - SERVER_PORT=7004
      - LOG_PATH=/app/logs
    ports:
      - "7004:7004"
    volumes:
      - ./logs:/app/logs
    depends_on:
      db:
        condition: service_healthy
    restart: unless-stopped

  # Certificate Service
  certificate-service:
    image: whodas/certificate-service:latest
    container_name: whodas-certificate-service
    environment:
      - DB_HOST=db
      - DB_PORT=5432
      - DB_NAME=\${DB_NAME:-whodas}
      - DB_USERNAME=\${DB_USERNAME:-postgres}
      - DB_PASSWORD=\${DB_PASSWORD:-postgres}
      - SERVER_PORT=7005
      - NOTIFICATION_SERVICE_URL=http://notification-service:7007
      - LOG_PATH=/app/logs
    ports:
      - "7005:7005"
    volumes:
      - ./logs:/app/logs
    depends_on:
      db:
        condition: service_healthy
    restart: unless-stopped

  # Document Service
  document-service:
    image: whodas/document-service:latest
    container_name: whodas-document-service
    environment:
      - DB_HOST=db
      - DB_PORT=5432
      - DB_NAME=\${DB_NAME:-whodas}
      - DB_USERNAME=\${DB_USERNAME:-postgres}
      - DB_PASSWORD=\${DB_PASSWORD:-postgres}
      - SERVER_PORT=7006
      - PATIENT_SERVICE_URL=http://patient-service:7002
      - QUESTIONNAIRE_SERVICE_URL=http://questionnaire-service:7003
      - ASSESSMENT_SERVICE_URL=http://assessment-service:7004
      - LOG_PATH=/app/logs
    ports:
      - "7006:7006"
    volumes:
      - ./logs:/app/logs
    depends_on:
      db:
        condition: service_healthy
      patient-service:
        condition: service_started
      questionnaire-service:
        condition: service_started
      assessment-service:
        condition: service_started
    restart: unless-stopped

  # Notification Service
  notification-service:
    image: whodas/notification-service:latest
    container_name: whodas-notification-service
    environment:
      - DB_HOST=db
      - DB_PORT=5432
      - DB_NAME=\${DB_NAME:-whodas}
      - DB_USERNAME=\${DB_USERNAME:-postgres}
      - DB_PASSWORD=\${DB_PASSWORD:-postgres}
      - SERVER_PORT=7007
      - LOG_PATH=/app/logs
    ports:
      - "7007:7007"
    volumes:
      - ./logs:/app/logs
    depends_on:
      db:
        condition: service_healthy
    restart: unless-stopped

  # User Service (registrazione utenze)
  user-service:
    image: whodas/user-service:latest
    container_name: whodas-user-service
    environment:
      - DB_HOST=db
      - DB_PORT=5432
      - DB_NAME=\${DB_NAME:-whodas}
      - DB_USERNAME=\${DB_USERNAME:-postgres}
      - DB_PASSWORD=\${DB_PASSWORD:-postgres}
      - SERVER_PORT=7008
      - KEYCLOAK_BASE_URL=http://keycloak:8080
      - KEYCLOAK_REALM=whodas-realm
      - KEYCLOAK_ADMIN=${KEYCLOAK_ADMIN:-admin}
      - KEYCLOAK_ADMIN_PASSWORD=${KEYCLOAK_ADMIN_PASSWORD:-admin}
      - KEYCLOAK_LDAP_PROVIDER_ID=a81a47e5-121c-4d8b-b480-3b6e1029f267
      - LDAP_URL=ldap://ldap:389
      - LDAP_ADMIN_PASSWORD=${LDAP_ADMIN_PASSWORD:-admin}
      - MAIL_HOST=${MAIL_HOST:-smtp-mail.outlook.com}
      - MAIL_PORT=${MAIL_PORT:-587}
      - MAIL_USERNAME=${MAIL_USERNAME}
      - MAIL_PASSWORD=${MAIL_PASSWORD}
      - APP_EMAIL_ENABLED=true
      - APP_FRONTEND_URL=http://localhost
      - LOG_PATH=/app/logs
    ports:
      - "7008:7008"
    volumes:
      - ./logs:/app/logs
    depends_on:
      db:
        condition: service_healthy
      ldap:
        condition: service_started
      keycloak:
        condition: service_started
    restart: unless-stopped

  # Keycloak SSO
  keycloak-db:
    image: postgres:16-alpine
    container_name: whodas-keycloak-db
    environment:
      POSTGRES_USER: \${KC_DB_USERNAME:-keycloak}
      POSTGRES_PASSWORD: \${KC_DB_PASSWORD:-keycloak}
      POSTGRES_DB: \${KC_DB_NAME:-keycloak}
    volumes:
      - keycloak_db_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U keycloak"]
      interval: 5s
      timeout: 5s
      retries: 10

  # LDAP (OpenLDAP) - base DN dc=whodascompany,dc=local
  ldap:
    image: osixia/openldap:1.5.0
    container_name: whodas-ldap
    command: --copy-service
    environment:
      LDAP_ORGANISATION: Whodas Company
      LDAP_DOMAIN: whodascompany.local
      LDAP_ADMIN_PASSWORD: \${LDAP_ADMIN_PASSWORD:-admin}
      LDAP_TLS: "false"
    ports:
      - "389:389"
    volumes:
      - ldap_data:/var/lib/ldap
      - ldap_config:/etc/ldap/slapd.d
      - ./ldap/bootstrap.ldif:/container/service/slapd/assets/config/bootstrap/ldif/custom/bootstrap.ldif:ro
    restart: unless-stopped

  keycloak:
    image: quay.io/keycloak/keycloak:23.0.7
    container_name: whodas-keycloak
    command: start-dev
    environment:
      KC_DB_USERNAME: \${KC_DB_USERNAME:-keycloak}
      KC_DB_PASSWORD: \${KC_DB_PASSWORD:-keycloak}
      KC_DB_NAME: \${KC_DB_NAME:-keycloak}
      KC_DB_HOST: keycloak-db
      KC_DB_PORT: 5432
      KC_HOSTNAME: localhost
      KC_HOSTNAME_STRICT: false
      KC_HOSTNAME_STRICT_BACKCHANNEL: false
      KC_PROXY_ENABLED: true
      KEYCLOAK_ADMIN: \${KC_ADMIN_USER:-admin}
      KEYCLOAK_ADMIN_PASSWORD: \${KC_ADMIN_PASS:-admin}
    ports:
      - "8180:8080"
    depends_on:
      keycloak-db:
        condition: service_healthy
      ldap:
        condition: service_started
    restart: unless-stopped
    extra_hosts:
      - "host.docker.internal:host-gateway"
    volumes:
      - ./keycloak-realm.json:/keycloak/realm.json:ro
      - ./setup-keycloak.js:/setup-keycloak.js:ro

  # Provisioning one-shot del realm whodas-realm (keycloak-realm.json) tramite setup-keycloak.js
  keycloak-setup:
    image: node:20-alpine
    container_name: whodas-keycloak-setup
    working_dir: /app
    environment:
      KEYCLOAK_URL: http://keycloak:8080
      KC_ADMIN_USER: \${KC_ADMIN_USER:-admin}
      KC_ADMIN_PASS: \${KC_ADMIN_PASS:-admin}
      REALM_FILE: /app/keycloak-realm.json
    command:
      - sh
      - -c
      - until wget -q -O /dev/null http://keycloak:8080/realms/master; do echo "attesa keycloak..."; sleep 5; done; node setup-keycloak.js
    volumes:
      - ./keycloak-realm.json:/app/keycloak-realm.json:ro
      - ./setup-keycloak.js:/app/setup-keycloak.js:ro
    depends_on:
      keycloak:
        condition: service_started
      ldap:
        condition: service_started
    restart: "no"

  # API Gateway
  gateway:
    image: whodas/gateway:latest
    container_name: whodas-gateway
    environment:
      - DB_HOST=db
      - DB_PORT=5432
      - DB_NAME=\${DB_NAME:-whodas}
      - DB_USERNAME=\${DB_USERNAME:-postgres}
      - DB_PASSWORD=\${DB_PASSWORD:-postgres}
      - SERVER_PORT=7001
      - KEYCLOAK_BASE_URL=http://host.docker.internal:8180
      - PATIENT_SERVICE_URL=http://patient-service:7002
      - QUESTIONNAIRE_SERVICE_URL=http://questionnaire-service:7003
      - ASSESSMENT_SERVICE_URL=http://assessment-service:7004
      - CERTIFICATE_SERVICE_URL=http://certificate-service:7005
      - DOCUMENT_SERVICE_URL=http://document-service:7006
      - NOTIFICATION_SERVICE_URL=http://notification-service:7007
      - USER_SERVICE_URL=http://user-service:7008
      - SPRING_CONFIG_ADDITIONAL_LOCATION=file:/config/
      - LOG_PATH=/app/logs
    volumes:
      - ./whodas-gateway/application.yml:/config/application.yml:ro
      - ./logs:/app/logs
    ports:
      - "7001:7001"
    depends_on:
      keycloak:
        condition: service_started
      patient-service:
        condition: service_started
      questionnaire-service:
        condition: service_started
      assessment-service:
        condition: service_started
      certificate-service:
        condition: service_started
      document-service:
        condition: service_started
      notification-service:
        condition: service_started
    restart: unless-stopped

  # Frontend (standalone)
  frontend:
    image: whodas/frontend:latest
    container_name: whodas-fe-standalone
    ports:
      - "80:80"
    restart: unless-stopped

volumes:
  postgres_data:
  keycloak_db_data:
  ldap_data:
  ldap_config:
  mailserver_data:
  mailserver_logs:
  mailserver_config:
"@

$prodCompose | Set-Content -Path "$tempDir\config\docker-compose.prod.yml" -Encoding UTF8
Write-Host "  File di configurazione copiati" -ForegroundColor Green

# 8. Trasferimento via SCP
Write-Host "[8/8] Trasferimento su Oracle Cloud via SCP..." -ForegroundColor Yellow
Write-Host "  Connessione a $OracleUser@$OracleIp..." -ForegroundColor Gray

# Crea directory remota
ssh -i $SshKeyPath -o StrictHostKeyChecking=no $OracleUser@$OracleIp "mkdir -p $RemotePath/config/ldap $RemotePath/config/DLLDB $RemotePath/config/whodas-gateway $RemotePath/logs"

# Trasferisci archivio immagini
Write-Host "  Invio archivio immagini ($sizeMB MB)..." -ForegroundColor Cyan
scp -i $SshKeyPath -o StrictHostKeyChecking=no $localArchive "${OracleUser}@${OracleIp}:${RemotePath}/"

# Trasferisci configurazione
Write-Host "  Invio file configurazione..." -ForegroundColor Cyan
scp -i $SshKeyPath -o StrictHostKeyChecking=no -r $tempDir\config\* "${OracleUser}@${OracleIp}:${RemotePath}/config/"

# Crea script remoto
$remoteScript = @"
#!/usr/bin/env bash
set -euo pipefail

REMOTE_PATH="$RemotePath"
cd "\$REMOTE_PATH"

echo "=== Whodas2.0 Remote Migration Script ==="
echo "Working in: \$REMOTE_PATH"

# 1. Installa Docker se non presente
if ! command -v docker &> /dev/null; then
    echo "[1/6] Installazione Docker..."
    sudo dnf config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo
    sudo dnf install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin
    sudo systemctl enable --now docker
    sudo usermod -aG docker \$USER
    echo "Docker installato. Nota: potresti dover riavviare la sessione SSH per usare docker senza sudo."
else
    echo "[1/6] Docker già installato: \$(docker --version)"
fi

# 2. Carica immagini
echo "[2/6] Caricamento immagini Docker..."
if [[ -f "whodas-images.tar.gz" ]]; then
    gunzip -c whodas-images.tar.gz | docker load
    echo "Immagini caricate con successo"
else
    echo "ERRORE: whodas-images.tar.gz non trovato"
    exit 1
fi

# 3. Crea directory per volumi bind-mount
echo "[3/6] Creazione directory per volumi..."
mkdir -p logs
mkdir -p config/DLLDB
mkdir -p config/ldap
mkdir -p config/whodas-gateway

# 4. Copia file di configurazione necessari
echo "[4/6] Verifica file configurazione..."
ls -la config/

# 5. Avvia stack con docker-compose
echo "[5/6] Avvio stack Whodas..."
docker compose -f config/docker-compose.prod.yml up -d

# 6. Verifica stato
echo "[6/6] Verifica container..."
sleep 10
docker compose -f config/docker-compose.prod.yml ps

echo ""
echo "=== Migrazione completata ==="
echo "Container in esecuzione:"
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
echo ""
echo "Frontend: http://<IP_PUBBLICO_ORACLE>"
echo "Gateway API: http://<IP_PUBBLICO_ORACLE>:7001"
echo "Keycloak: http://<IP_PUBBLICO_ORACLE>:8180"
echo "Mailserver: porte 25, 587"
echo "LDAP: porta 389"
"@

$remoteScriptPath = "$tempDir\migrate-remote.sh"
$remoteScript | Set-Content -Path $remoteScriptPath -Encoding UTF8
Write-Host "  Invio script remoto..." -ForegroundColor Cyan
scp -i $SshKeyPath -o StrictHostKeyChecking=no $remoteScriptPath "${OracleUser}@${OracleIp}:${RemotePath}/migrate-remote.sh"
ssh -i $SshKeyPath -o StrictHostKeyChecking=no $OracleUser@$OracleIp "chmod +x $RemotePath/migrate-remote.sh"

Write-Host ""
Write-Host "=== MIGRAZIONE LOCALE COMPLETATA ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "Prossimi passi DA ESEGUIRE TU su Oracle Cloud:" -ForegroundColor Yellow
Write-Host "  1. Connetti via SSH: ssh -i $SshKeyPath $OracleUser@$OracleIp"
Write-Host "  2. Esegui: cd $RemotePath && ./migrate-remote.sh"
Write-Host ""
Write-Host "Nota: Se Docker viene installato per la prima volta, dopo l'installazione" -ForegroundColor Gray
Write-Host "devi uscire e rientrare nella sessione SSH (o riavviare) per usare" -ForegroundColor Gray
Write-Host "docker senza sudo. Lo script lo gestisce automaticamente." -ForegroundColor Gray
Write-Host ""
Write-Host "Porte da aprire su Oracle Cloud (Security List / Network Security Group):" -ForegroundColor Yellow
Write-Host "  22 (SSH), 80 (Frontend), 7001-7008 (API Services), 8180 (Keycloak)," -ForegroundColor Yellow
Write-Host "  25, 587 (Mailserver), 389 (LDAP), 5432 (PostgreSQL - opzionale se solo interno)" -ForegroundColor Yellow