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
  
  // Search for user by username
  console.log('\nSearching for user newuser01...');
  const search = await request('GET', 'http://keycloak:8080/admin/realms/whodas-realm/users?username=newuser01&exact=true', {
    headers: { Authorization: 'Bearer ' + token }
  });
  console.log('Search result:', JSON.stringify(search.body, null, 2));
  
  // Try role mapping with search result ID
  if (search.body && search.body.length > 0) {
    const userId = search.body[0].id;
    console.log('\nTrying role mapping with search result ID:', userId);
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
}

main().catch(e => console.error(e));