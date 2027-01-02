/**
 * SmartPaint AI - Gradual Ramp Load Test (k6)
 * Max 25 simulated virtual users (VUs). Requires ALLOW_LOAD_TEST=true.
 */
import http from 'k6/http';
import { check, sleep } from 'k6';

if (__ENV.ALLOW_LOAD_TEST !== 'true') {
  throw new Error('Safety guard: set ALLOW_LOAD_TEST=true to execute load testing against local/staging.');
}

const API_BASE = __ENV.API_BASE_URL || 'http://127.0.0.1/SmartPaintAI/backend';

export const options = {
  stages: [
    { duration: '30s', target: 5 },
    { duration: '1m', target: 15 },
    { duration: '1m', target: 25 },
    { duration: '30s', target: 0 },
  ],
  thresholds: {
    http_req_duration: ['p(95)<800', 'p(99)<1500'],
    http_req_failed: ['rate<0.05'],
  },
};

export default function () {
  const stats = http.get(`${API_BASE}/dashboard/get_stats.php`);
  check(stats, { 'stats 200': (r) => r.status === 200 });

  const products = http.get(`${API_BASE}/products/get_products.php`);
  check(products, { 'products 200': (r) => r.status === 200 });

  const search = http.get(`${API_BASE}/search/search.php?q=white`);
  check(search, { 'search 200': (r) => r.status === 200 });

  sleep(1);
}
