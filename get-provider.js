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
  
  const components = await request('GET', 'http://keycloak:8080/admin/realms/whodas-realm/components', {
    headers: { Authorization: 'Bearer ' + token }
  });
  console.log('Components:', JSON.stringify(components.body, null, 2));
}

main().catch(e => console.error(e));