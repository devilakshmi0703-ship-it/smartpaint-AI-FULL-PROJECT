/**
 * SmartPaint AI - Safe k6 Smoke Performance Test
 * Low-load verification profile (max 5 VUs, 30s). Run ONLY against local/staging!
 */
import http from 'k6/http';
import { check, sleep } from 'k6';

const API_BASE = __ENV.API_BASE_URL || 'http://127.0.0.1/SmartPaintAI/backend';

export const options = {
  vus: 5,
  duration: '30s',
  thresholds: {
    http_req_duration: ['p(95)<500', 'p(99)<1000'],
    http_req_failed: ['rate<0.02'],
  },
};

export default function () {
  const endpoints = [
    '/dashboard/get_stats.php',
    '/products/get_products.php',
    '/customers/get_customers.php',
    '/suppliers/get_suppliers.php',
    '/expenses/get_expenses.php',
    '/employees/get_employees.php',
    '/billing/get_orders.php',
    '/purchase_orders/get_orders.php',
    '/prediction/color_predict.php?room=living',
    '/search/search.php?q=paint',
  ];

  for (const ep of endpoints) {
    const res = http.get(`${API_BASE}${ep}`, { tags: { endpoint: ep } });
    check(res, {
      'status is 200': (r) => r.status === 200,
      'response is JSON': (r) => String(r.headers['Content-Type'] || '').includes('application/json'),
      'response under 500ms': (r) => r.timings.duration < 500,
    });
  }
  sleep(1);
}
