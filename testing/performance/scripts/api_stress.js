/**
 * SmartPaint AI - Safe Controlled Stress Test (k6)
 * Gradually ramps to 50 VUs. Requires ALLOW_LOAD_TEST=true. Local/staging ONLY.
 */
import http from 'k6/http';
import { check, sleep } from 'k6';

if (__ENV.ALLOW_LOAD_TEST !== 'true') {
  throw new Error('Safety guard: set ALLOW_LOAD_TEST=true to run stress test.');
}

const API_BASE = __ENV.API_BASE_URL || 'http://127.0.0.1/SmartPaintAI/backend';

export const options = {
  stages: [
    { duration: '30s', target: 10 },
    { duration: '1m', target: 30 },
    { duration: '1m', target: 50 },
    { duration: '30s', target: 0 },
  ],
  thresholds: {
    http_req_duration: ['p(95)<1500'],
    http_req_failed: ['rate<0.10'],
  },
};

export default function () {
  const res = http.get(`${API_BASE}/products/get_products.php`);
  check(res, { 'status 200': (r) => r.status === 200 });
  sleep(0.5);
}
