const fs = require('fs');
const http = require('http');

async function request(method, target, { body, raw, headers = {} } = {}) {
  return new Promise((resolve, reject) => {
    const url = new URL(target);
    const payload = raw !== undefined ? raw : (body ? JSON.stringify(body) : null);
    const finalHeaders = Object.assign({ Accept: 'application/json' }, headers);
    if (payload) { 
      if (!finalHeaders['Content-Type']) {
        finalHeaders['Content-Type'] = raw !== undefined ? 'application/x-www-form-urlencoded' : 'application/json';
      }
      finalHeaders['Content-Length'] = Buffer.byteLength(payload); 
    }
    const opts = {
      protocol: url.protocol,
      hostname: url.hostname,
      port: url.port || (url.protocol === 'https:' ? 443 : 80),
      path: url.pathname + url.search,
      method,
      headers: finalHeaders
    };
    const req = http.request(opts, (res) => {
      let raw = ''; res.setEncoding('utf8'); res.on('data', c => raw += c); res.on('end', () => {
        try { resolve({ status: res.statusCode, body: raw ? JSON.parse(raw) : null }); } catch { resolve({ status: res.statusCode, body: raw }); }
      });
    });
    req.on('error', reject); req.setTimeout(20000, () => req.destroy(new Error('timeout'))); if (payload) req.write(payload); req.end();
  });
}

async function getToken() {
  const form = 'username=admin&password=admin&grant_type=password&client_id=admin-cli';
  const res = await request('POST', 'http://keycloak:8080/realms/master/protocol/openid-connect/token', {
    body: null, raw: form, headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
  });
  return res.body.access_token;
}

async function main() {
  const token = await getToken();
  console.log('Token:', token.substring(0, 20) + '...');
  
  // Try sync with first provider ID
  const providerId1 = 'a81a47e5-121c-4d8b-b480-3b6e1029f267';
  console.log('\nTrying sync with provider ID:', providerId1);
  const sync1 = await request('POST', `http://keycloak:8080/admin/realms/whodas-realm/user-storage/${providerId1}/sync?direction=fetch&action=triggerFullSync`, {
    headers: { Authorization: 'Bearer ' + token }
  });
  console.log('Sync 1 result:', sync1.status, sync1.body);
  
  // Try sync with second provider ID
  const providerId2 = '6206c6e6-b9d2-4221-aa2f-409aff5ff7c1';
  console.log('\nTrying sync with provider ID:', providerId2);
  const sync2 = await request('POST', `http://keycloak:8080/admin/realms/whodas-realm/user-storage/${providerId2}/sync?direction=fetch&action=triggerFullSync`, {
    headers: { Authorization: 'Bearer ' + token }
  });
  console.log('Sync 2 result:', sync2.status, sync2.body);
}

main().catch(e => console.error(e));