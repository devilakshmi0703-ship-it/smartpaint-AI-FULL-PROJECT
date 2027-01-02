/**
 * SmartPaint AI - Safe Controlled Spike Test (k6)
 * Short burst to 40 VUs then recovery. Requires ALLOW_LOAD_TEST=true. Local/staging ONLY.
 */
import http from 'k6/http';
import { check, sleep } from 'k6';

if (__ENV.ALLOW_LOAD_TEST !== 'true') {
  throw new Error('Safety guard: set ALLOW_LOAD_TEST=true to run spike test.');
}

const API_BASE = __ENV.API_BASE_URL || 'http://127.0.0.1/SmartPaintAI/backend';

export const options = {
  stages: [
    { duration: '20s', target: 5 },
    { duration: '10s', target: 40 },
    { duration: '30s', target: 40 },
    { duration: '20s', target: 5 },
    { duration: '15s', target: 0 },
  ],
  thresholds: {
    http_req_duration: ['p(95)<2000'],
    http_req_failed: ['rate<0.10'],
  },
};

export default function () {
  const res = http.get(`${API_BASE}/dashboard/get_stats.php`);
  check(res, { 'status 200': (r) => r.status === 200 });
  sleep(0.5);
}
