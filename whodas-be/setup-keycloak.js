#!/usr/bin/env node
/**
 * Keycloak Setup Script
 * Updates client "whodas20-client" to enable direct access grants
 * Tests authentication with username/password
 */

const http = require('http');

const KEYCLOAK_HOST = 'localhost';
const KEYCLOAK_PORT = 8080;
const ADMIN_USER = 'admin';
const ADMIN_PASS = 'admin';
const REALM = 'whodas-realm';
const CLIENT_ID = 'whodas20-client';
const CLIENT_SECRET = 'whodas20-key';

function makeRequest(options, body) {
    return new Promise((resolve, reject) => {
        const req = http.request(options, (res) => {
            let data = '';
            res.on('data', chunk => data += chunk);
            res.on('end', () => {
                try {
                    resolve({ status: res.statusCode, body: JSON.parse(data) });
                } catch (e) {
                    resolve({ status: res.statusCode, body: data });
                }
            });
        });
        req.on('error', reject);
        if (body) req.write(body);
        req.end();
    });
}

async function main() {
    console.log('Keycloak Setup');
    console.log('============');
    
    // Step 1: Get Admin Token from master realm
    console.log('[1/3] Getting admin token from master...');
    
    const tokenData = `username=${ADMIN_USER}&password=${ADMIN_PASS}&client_id=admin-cli&grant_type=password`;
    
    const tokenResult = await makeRequest({
        hostname: KEYCLOAK_HOST,
        port: KEYCLOAK_PORT,
        path: '/realms/master/protocol/openid-connect/token',
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        }
    }, tokenData);
    
    if (!tokenResult.body || !tokenResult.body.access_token) {
        console.log('ERROR: Failed to get token');
        process.exit(1);
    }
    
    const MASTER_TOKEN = tokenResult.body.access_token;
    console.log('OK: Token obtained');
    
    // Step 2: Update client to enable direct access grants
    console.log('[2/3] Updating client...');
    
    const clientConfig = JSON.stringify({
        clientId: CLIENT_ID,
        name: 'WHODAS 2.0 Backend',
        enabled: true,
        clientAuthenticatorType: 'client-secret',
        secret: CLIENT_SECRET,
        standardFlowEnabled: true,
        implicitFlowEnabled: false,
        serviceAccountsEnabled: false,
        directAccessGrantsEnabled: true,
        redirectUris: ['http://localhost:4200/*'],
        webOrigins: ['http://localhost:4200'],
        protocol: 'openid-connect',
        attributes: {
            'access.token.lifespan': '3600',
            'refresh.token.lifespan': '86400'
        }
    });
    
    const updateResult = await makeRequest({
        hostname: KEYCLOAK_HOST,
        port: KEYCLOAK_PORT,
        path: `/admin/realms/${REALM}/clients/${CLIENT_ID}`,
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${MASTER_TOKEN}`
        }
    }, clientConfig);
    
    console.log('Update response:', updateResult.status);
    
    if (updateResult.status === 204) {
        console.log('OK: Client updated with direct access grants');
    } else {
        console.log('ERROR: Failed to update client');
        console.log('Response:', JSON.stringify(updateResult.body));
    }
    
    // Step 3: Test Authentication
    console.log('[3/3] Testing authentication...');
    
    const authData = `username=testuser&password=test123&client_id=${CLIENT_ID}&grant_type=password`;
    
    const authResult = await makeRequest({
        hostname: KEYCLOAK_HOST,
        port: KEYCLOAK_PORT,
        path: `/realms/${REALM}/protocol/openid-connect/token`,
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        }
    }, authData);
    
    console.log('Auth response:', authResult.status);
    
    if (authResult.body && authResult.body.access_token) {
        console.log('OK: Authentication successful');
        console.log('Token obtained for client ' + CLIENT_ID);
    } else {
        console.log('ERROR: Authentication failed');
        console.log('Response:', JSON.stringify(authResult.body));
    }
    
    console.log('');
    console.log('Setup Complete!');
    console.log('Realm: ' + REALM);
    console.log('Client ID: ' + CLIENT_ID);
    console.log('Client Secret: ' + CLIENT_SECRET);
}

main().catch(err => console.error('ERROR:', err));