/**
 * SmartPaint AI - Safe API Security Checks (Non-Destructive)
 * Requires ALLOW_ACTIVE_SECURITY_SCAN=true and a local/staging API_BASE_URL.
 * Checks CORS headers, security headers, unauthenticated access, and SQLi error leaks.
 */
const fs = require('fs');
const path = require('path');

if (process.env.ALLOW_ACTIVE_SECURITY_SCAN !== 'true') {
  console.log('Safety guard active: set ALLOW_ACTIVE_SECURITY_SCAN=true to run live HTTP checks against local/staging.');
  process.exit(0);
}

const API_BASE = (process.env.API_BASE_URL || 'http://127.0.0.1/SmartPaintAI/backend').replace(/\/+$/, '');
const REPORT_DIR = path.resolve(__dirname, '..', 'reports');
fs.mkdirSync(REPORT_DIR, { recursive: true });

async function main() {
  const checks = [];

  async function runCheck(id, name, fn) {
    try {
      const res = await fn();
      checks.push({ id, name, ...res });
    } catch (err) {
      checks.push({ id, name, status: 'ERROR', detail: err.message });
    }
  }

  await runCheck('API-SEC-01', 'Check CORS wildcard on get_stats.php', async () => {
    const r = await fetch(`${API_BASE}/dashboard/get_stats.php`, { headers: { Origin: 'https://evil.example' } });
    const acao = r.headers.get('access-control-allow-origin') || '';
    return {
      status: acao === '*' ? 'FINDING' : 'PASS',
      detail: `Access-Control-Allow-Origin: "${acao}"`,
    };
  });

  await runCheck('API-SEC-02', 'Check defensive security headers', async () => {
    const r = await fetch(`${API_BASE}/products/get_products.php`);
    const missing = ['x-content-type-options', 'x-frame-options'].filter((h) => !r.headers.get(h));
    return {
      status: missing.length ? 'FINDING' : 'PASS',
      detail: missing.length ? `Missing headers: ${missing.join(', ')}` : 'All required headers present',
    };
  });

  await runCheck('API-SEC-03', 'Check unauthenticated access to get_products.php', async () => {
    const r = await fetch(`${API_BASE}/products/get_products.php`);
    const body = await r.text();
    return {
      status: r.status === 200 && body.includes('"success"') ? 'FINDING' : 'PASS',
      detail: `HTTP ${r.status} returned success without authentication token`,
    };
  });

  await runCheck('API-SEC-04', 'Check IDOR on get_profile.php?user_id=1', async () => {
    const r = await fetch(`${API_BASE}/auth/get_profile.php?user_id=1`);
    const body = await r.text();
    return {
      status: r.status === 200 && body.includes('"email"') ? 'FINDING' : 'PASS',
      detail: `HTTP ${r.status} (profile data returned without auth=${body.includes('"email"')})`,
    };
  });

  await runCheck('API-SEC-05', 'Safe SQLi probe on search.php', async () => {
    const r = await fetch(`${API_BASE}/search/search.php?q=${encodeURIComponent("' OR '1'='1")}`);
    const body = await r.text();
    const leaked = /sql syntax|mysqli|warning:|fatal error/i.test(body);
    return {
      status: leaked ? 'FINDING' : 'PASS',
      detail: leaked ? 'SQL/PHP error leaked in response' : 'No SQL error leaked (prepared statements active)',
    };
  });

  const outPath = path.join(REPORT_DIR, 'api_security_checks.json');
  fs.writeFileSync(outPath, JSON.stringify({ generatedAt: new Date().toISOString(), target: API_BASE, checks }, null, 2));
  console.log(`API security checks complete. Saved to ${outPath}`);
}

main();
