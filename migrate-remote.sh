#!/usr/bin/env bash
# migrate-remote.sh - Script di migrazione remoto per Oracle Cloud (Oracle Linux 9)
# Eseguire sull'istanza Oracle Cloud dopo aver trasferito i file con migrate-local.ps1

set -euo pipefail

REMOTE_PATH="/home/opc/whodas-migration"
cd "$REMOTE_PATH"

echo "=== Whodas2.0 Remote Migration Script ==="
echo "Working in: $REMOTE_PATH"

# 1. Installa Docker se non presente
if ! command -v docker &> /dev/null; then
    echo "[1/6] Installazione Docker..."
    sudo dnf config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo
    sudo dnf install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin
    sudo systemctl enable --now docker
    sudo usermod -aG docker $USER
    echo "Docker installato. Nota: potresti dover riavviare la sessione SSH per usare docker senza sudo."
else
    echo "[1/6] Docker già installato: $(docker --version)"
fi

# 2. Carica immagini
echo "[2/6] Caricamento immagini Docker..."
if [[ -f "whodas-images.tar" ]]; then
    docker load -i whodas-images.tar
    echo "Immagini caricate con successo"
else
    echo "ERRORE: whodas-images.tar non trovato"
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