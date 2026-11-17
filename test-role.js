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
  
  // Check if role exists
  console.log('\nChecking realm roles...');
  const roles = await request('GET', 'http://keycloak:8080/admin/realms/whodas-realm/roles', {
    headers: { Authorization: 'Bearer ' + token }
  });
  console.log('Roles:', JSON.stringify(roles.body, null, 2));
  
  // Check if user exists
  const userId = '125bd56c-a466-41f2-959b-f0e8371b3a25';
  console.log('\nChecking user:', userId);
  const user = await request('GET', `http://keycloak:8080/admin/realms/whodas-realm/users/${userId}`, {
    headers: { Authorization: 'Bearer ' + token }
  });
  console.log('User:', JSON.stringify(user.body, null, 2));
  
  // Try to get user's realm role mappings
  console.log('\nGetting user realm role mappings...');
  const roleMappings = await request('GET', `http://keycloak:8080/admin/realms/whodas-realm/users/${userId}/role-mappings/realm`, {
    headers: { Authorization: 'Bearer ' + token }
  });
  console.log('Role mappings:', JSON.stringify(roleMappings.body, null, 2));
  
  // Try to assign role
  console.log('\nTrying to assign role "user"...');
  const assign = await request('POST', `http://keycloak:8080/admin/realms/whodas-realm/users/${userId}/role-mappings/realm`, {
    body: [{ name: "user" }],
    headers: { Authorization: 'Bearer ' + token }
  });
  console.log('Assign result:', assign.status, assign.body);
}

main().catch(e => console.error(e));