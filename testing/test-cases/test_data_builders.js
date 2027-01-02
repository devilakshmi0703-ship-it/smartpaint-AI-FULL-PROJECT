/**
 * SmartPaint AI - 1,200 Unique, Project-Specific Test Case Builders
 * Grounded strictly in real Android activities, React routes, PHP endpoints, and DB schema.
 */

const WEB_ROUTES = [
  { route: '/login', mod: 'Authentication', name: 'Login Page' },
  { route: '/signup', mod: 'Authentication', name: 'Signup Page' },
  { route: '/forgot-password', mod: 'Authentication', name: 'Forgot Password Page' },
  { route: '/dashboard', mod: 'Dashboard', name: 'Dashboard Page' },
  { route: '/inventory', mod: 'Inventory', name: 'Inventory Page' },
  { route: '/billing', mod: 'Billing', name: 'Billing Page' },
  { route: '/orders', mod: 'Orders', name: 'Order History Page' },
  { route: '/customers', mod: 'Customers', name: 'Customers Page' },
  { route: '/analytics', mod: 'Analytics', name: 'Analytics Page' },
  { route: '/suppliers', mod: 'Suppliers', name: 'Suppliers Page' },
  { route: '/purchase-orders', mod: 'Purchase Orders', name: 'Purchase Orders Page' },
  { route: '/expenses', mod: 'Expenses', name: 'Expenses Page' },
  { route: '/employees', mod: 'Employees', name: 'Employees Page' },
  { route: '/ai/color-predictor', mod: 'AI Color Predictor', name: 'Color Predictor Page' },
  { route: '/ai/business-forecast', mod: 'AI Business Forecast', name: 'Business Forecast Page' },
  { route: '/ai/wall-visualizer', mod: 'AI Wall Visualizer', name: 'Wall Visualizer Page' },
  { route: '/search', mod: 'Global Search', name: 'Search Page' },
  { route: '/profile', mod: 'User Profile', name: 'Profile Page' },
  { route: '/settings', mod: 'Settings', name: 'Settings Page' },
  { route: '/help', mod: 'Help & Support', name: 'Help Page' },
  { route: '/about', mod: 'About', name: 'About Page' },
];

const ANDROID_ACTIVITIES = [
  { act: 'SplashActivity', mod: 'App Launch' },
  { act: 'MainActivity', mod: 'Login & Auth' },
  { act: 'SignupActivity', mod: 'Registration' },
  { act: 'ForgotPasswordActivity', mod: 'Password Recovery' },
  { act: 'DashboardActivity', mod: 'Dashboard' },
  { act: 'InventoryActivity', mod: 'Inventory' },
  { act: 'AddProductActivity', mod: 'Add Product' },
  { act: 'AddItemActivity', mod: 'Add Item' },
  { act: 'BillingActivity', mod: 'Billing' },
  { act: 'OrderHistoryActivity', mod: 'Order History' },
  { act: 'CustomersActivity', mod: 'Customers' },
  { act: 'AddCustomerActivity', mod: 'Add Customer' },
  { act: 'SuppliersActivity', mod: 'Suppliers' },
  { act: 'PurchaseOrderActivity', mod: 'Purchase Orders' },
  { act: 'ExpensesActivity', mod: 'Expenses' },
  { act: 'EmployeesActivity', mod: 'Employees' },
  { act: 'AnalyticsActivity', mod: 'Analytics' },
  { act: 'PredictActivity', mod: 'AI Color Predict' },
  { act: 'BusinessPredictionsActivity', mod: 'AI Business Forecast' },
  { act: 'VisualizerActivity', mod: 'Wall Visualizer' },
  { act: 'SearchActivity', mod: 'Global Search' },
  { act: 'ProfileActivity', mod: 'Profile' },
  { act: 'EditProfileActivity', mod: 'Edit Profile' },
  { act: 'SettingsActivity', mod: 'Settings' },
  { act: 'HelpActivity', mod: 'Help & Feedback' },
  { act: 'AboutActivity', mod: 'About' },
];

const API_ENDPOINTS = [
  { method: 'POST', path: '/auth/login.php', mod: 'Auth API', payload: 'email, password' },
  { method: 'POST', path: '/auth/register.php', mod: 'Auth API', payload: 'name, email, password' },
  { method: 'POST', path: '/auth/forgot_password.php', mod: 'Auth API', payload: 'email' },
  { method: 'GET', path: '/auth/get_profile.php', mod: 'Auth API', payload: 'user_id' },
  { method: 'POST', path: '/auth/update_profile.php', mod: 'Auth API', payload: 'user_id, name, shop_name, contact_no, gst_no, location' },
  { method: 'GET', path: '/dashboard/get_stats.php', mod: 'Dashboard API', payload: 'none' },
  { method: 'GET', path: '/products/get_products.php', mod: 'Products API', payload: 'none' },
  { method: 'POST', path: '/products/add_product.php', mod: 'Products API', payload: 'name, color, price, quantity' },
  { method: 'POST', path: '/products/update_product.php', mod: 'Products API', payload: 'id, name, color, price, quantity' },
  { method: 'POST', path: '/products/delete_product.php', mod: 'Products API', payload: 'id' },
  { method: 'GET', path: '/customers/get_customers.php', mod: 'Customers API', payload: 'none' },
  { method: 'POST', path: '/customers/add_customer.php', mod: 'Customers API', payload: 'name, phone, points' },
  { method: 'POST', path: '/customers/update_customer.php', mod: 'Customers API', payload: 'id, name, phone, points' },
  { method: 'POST', path: '/customers/delete_customer.php', mod: 'Customers API', payload: 'id' },
  { method: 'GET', path: '/employees/get_employees.php', mod: 'Employees API', payload: 'none' },
  { method: 'POST', path: '/employees/add_employee.php', mod: 'Employees API', payload: 'name, role, status' },
  { method: 'POST', path: '/employees/update_employee.php', mod: 'Employees API', payload: 'id, name, role, status' },
  { method: 'POST', path: '/employees/delete_employee.php', mod: 'Employees API', payload: 'id' },
  { method: 'GET', path: '/suppliers/get_suppliers.php', mod: 'Suppliers API', payload: 'none' },
  { method: 'POST', path: '/suppliers/add_supplier.php', mod: 'Suppliers API', payload: 'name, contact, category' },
  { method: 'POST', path: '/suppliers/update_supplier.php', mod: 'Suppliers API', payload: 'id, name, contact, category' },
  { method: 'POST', path: '/suppliers/delete_supplier.php', mod: 'Suppliers API', payload: 'id' },
  { method: 'GET', path: '/expenses/get_expenses.php', mod: 'Expenses API', payload: 'none' },
  { method: 'POST', path: '/expenses/add_expense.php', mod: 'Expenses API', payload: 'title, category, amount, date' },
  { method: 'POST', path: '/expenses/update_expense.php', mod: 'Expenses API', payload: 'id, title, category, amount, date' },
  { method: 'POST', path: '/expenses/delete_expense.php', mod: 'Expenses API', payload: 'id' },
  { method: 'GET', path: '/purchase_orders/get_orders.php', mod: 'Purchase Orders API', payload: 'none' },
  { method: 'POST', path: '/purchase_orders/add_order.php', mod: 'Purchase Orders API', payload: 'supplier_name, item_name, quantity, total_cost, order_date, status' },
  { method: 'POST', path: '/purchase_orders/update_order.php', mod: 'Purchase Orders API', payload: 'id, supplier_name, item_name, quantity, total_cost, order_date, status' },
  { method: 'POST', path: '/purchase_orders/mark_received.php', mod: 'Purchase Orders API', payload: 'id' },
  { method: 'POST', path: '/purchase_orders/delete_order.php', mod: 'Purchase Orders API', payload: 'id' },
  { method: 'POST', path: '/billing/create_bill.php', mod: 'Billing API', payload: 'item_id, item_name, quantity, total_price' },
  { method: 'GET', path: '/billing/get_orders.php', mod: 'Billing API', payload: 'none' },
  { method: 'GET', path: '/prediction/color_predict.php', mod: 'Prediction API', payload: 'room' },
  { method: 'GET', path: '/search/search.php', mod: 'Search API', payload: 'q' },
  { method: 'POST', path: '/feedback/submit_feedback.php', mod: 'Feedback API', payload: 'user_id, message' },
  { method: 'GET', path: '/feedback/get_feedback.php', mod: 'Feedback API', payload: 'none' },
  { method: 'POST', path: '/billing/calculate_total.php', mod: 'Billing API', payload: 'price, quantity' },
];

function pad3(n) {
  return String(n).padStart(3, '0');
}

function makeRow({
  id, platform, module, type, scenario, preconditions, steps, data, expected,
  priority, severity, automation, evidence, remarks,
}) {
  return {
    id,
    platform,
    module,
    type,
    scenario,
    preconditions,
    steps,
    data,
    expected,
    actual: '',
    status: 'Not Executed',
    priority,
    severity,
    automation,
    evidence,
    remarks,
  };
}

function buildMobileCases() {
  const dimensions = [
    { type: 'Functional', aspect: 'screen launch & initial render', step: 'Open activity and verify layout inflates without crash', exp: 'Screen renders cleanly with all views visible', prio: 'High', sev: 'High', auto: 'Automated (Appium)' },
    { type: 'UI/UX', aspect: 'visual layout & text truncation check', step: 'Inspect labels, buttons, icons, and spacing on 1080x2400 screen', exp: 'No overlapping views, clipped labels, or broken drawables', prio: 'Medium', sev: 'Low', auto: 'Manual' },
    { type: 'Validation', aspect: 'empty/boundary input handling', step: 'Submit form or trigger action with empty or extreme values', exp: 'Clear inline validation or Toast shown; app never crashes', prio: 'High', sev: 'Medium', auto: 'Automated (Appium)' },
    { type: 'API Integration', aspect: 'Retrofit backend request & JSON parsing', step: 'Trigger data fetch/save against local backend and inspect response', exp: 'ApiResponse parsed correctly and UI updates accurately', prio: 'High', sev: 'High', auto: 'Automated (Appium)' },
    { type: 'Offline/Error', aspect: 'network timeout & unreachable backend handling', step: 'Enable airplane mode or stop Apache and open screen', exp: 'Friendly error message shown within OkHttp 4-6s timeout; no ANR', prio: 'High', sev: 'High', auto: 'Manual' },
    { type: 'Lifecycle', aspect: 'background/resume state persistence', step: 'Send app to background for 5s and return to foreground', exp: 'Activity resumes cleanly without losing entered state', prio: 'Medium', sev: 'Medium', auto: 'Automated (Appium)' },
    { type: 'Compatibility', aspect: 'portrait/landscape orientation rotation', step: 'Rotate device from portrait to landscape and back', exp: 'Layout adapts without crash or duplicated list items', prio: 'Medium', sev: 'Medium', auto: 'Automated (Appium)' },
    { type: 'Accessibility', aspect: 'TalkBack contentDescription & touch target >=48dp', step: 'Navigate controls via TalkBack and measure button dimensions', exp: 'Meaningful labels announced and touch targets meet 48dp minimum', prio: 'Medium', sev: 'Low', auto: 'Manual' },
    { type: 'Navigation', aspect: 'back stack, drawer & bottom nav transition', step: 'Navigate forward and press system Back button', exp: 'Returns to expected parent screen with clean back stack', prio: 'Medium', sev: 'Medium', auto: 'Manual' },
    { type: 'Stability', aspect: 'rapid repeated tap / scroll stress', step: 'Rapidly tap action buttons or fling RecyclerView 10 times', exp: 'No duplicate API writes, memory leak, or crash occurs', prio: 'High', sev: 'High', auto: 'Manual' },
    { type: 'Permissions', aspect: 'runtime permission & storage handling', step: 'Check behavior when optional permissions (CAMERA/FileProvider) are denied', exp: 'Graceful fallback message displayed without crash', prio: 'Medium', sev: 'Medium', auto: 'Manual' },
  ];

  const cases = [];
  let idx = 1;
  // 26 activities x 11 dimensions = 286 unique activity-specific cases
  for (const a of ANDROID_ACTIVITIES) {
    for (const d of dimensions) {
      if (idx > 300) break;
      cases.push(makeRow({
        id: `MOB-${pad3(idx++)}`,
        platform: 'Android (Java)',
        module: a.mod,
        type: d.type,
        scenario: `${a.act}: Verify ${d.aspect}`,
        preconditions: `SmartPaintAI debug APK installed on Android 10+ (API 29+); backend reachable at RetrofitClient base URL.`,
        steps: `1. Launch com.colourtrade.smartpaintai.\n2. Navigate to ${a.act}.\n3. ${d.step}.`,
        data: `Activity=${a.act}; API_BASE=http://10.0.2.2/SmartPaintAI/backend/`,
        expected: d.exp,
        priority: d.prio,
        severity: d.sev,
        automation: d.auto,
        evidence: `testing/mobile/reports/`,
        remarks: '',
      }));
    }
  }
  // 14 targeted Android-specific deep checks (PDF export, Camera, SharedPreferences, SQLite, FileProvider, etc.)
  const extras = [
    ['PDF Export', 'Functional', 'BillingActivity: Export invoice PDF using PdfExportHelper and FileProvider', 'Billing items added', '1. Tap Export PDF.\n2. Open generated PDF via FileProvider URI.', 'Invoice qty=2, total=2500', 'Valid PDF created and share sheet opens without FileUriExposedException', 'High', 'High', 'Manual'],
    ['Camera', 'Permissions', 'VisualizerActivity: Grant CAMERA permission and capture wall photo', 'Android API 29+ camera available', '1. Tap Capture Wall.\n2. Grant CAMERA permission.\n3. Take photo.', 'Permission=ALLOW', 'Wall image loads into visualizer preview without crash', 'High', 'High', 'Manual'],
    ['Camera', 'Permissions', 'VisualizerActivity: Deny CAMERA permission gracefully', 'CAMERA permission not granted', '1. Tap Capture Wall.\n2. Select Deny.', 'Permission=DENY', 'Helpful rationale shown; gallery fallback remains usable', 'Medium', 'Medium', 'Manual'],
    ['Session', 'Functional', 'SessionManager: Persist login state across cold app restart', 'Valid user logged in', '1. Force-stop app.\n2. Relaunch SplashActivity.', 'Session=active', 'User remains logged in and navigates to DashboardActivity', 'High', 'High', 'Manual'],
    ['Session', 'Functional', 'SessionManager: Clear stored session on logout', 'User authenticated', '1. Open Profile/Settings.\n2. Tap Logout.\n3. Relaunch app.', 'Action=logout', 'Session cleared; SplashActivity routes to MainActivity login', 'High', 'High', 'Manual'],
    ['Settings', 'Functional', 'RetrofitClient: Update custom server base URL in SettingsActivity', 'SettingsActivity open', '1. Enter custom LAN IP.\n2. Save.\n3. Relaunch DashboardActivity.', 'URL=http://10.0.2.2/SmartPaintAI/backend/', 'URL persisted in SmartPaintSettings SharedPreferences and applied', 'High', 'Medium', 'Manual'],
    ['Settings', 'Validation', 'RetrofitClient: Handle URL entered without http:// prefix', 'SettingsActivity open', '1. Enter 10.0.2.2/SmartPaintAI/backend.\n2. Save.', 'Raw URL without scheme', 'URL normalized with http:// prefix and trailing slash', 'Medium', 'Low', 'Manual'],
    ['Local DB', 'Functional', 'DatabaseHelper/DBHelper: Verify offline SQLite tables initialize cleanly', 'Fresh install', '1. Install APK fresh.\n2. Trigger local DB operations.', 'Clean DB', 'Local SQLite schema creates without SQLiteException', 'High', 'High', 'Manual'],
    ['Charts', 'UI/UX', 'AnalyticsActivity: Verify SimpleChartView renders empty vs populated datasets', 'AnalyticsActivity open', '1. Open with 0 sales.\n2. Open with populated sales.', '0 vs 10 records', 'Chart renders cleanly with no division-by-zero or blank crash', 'Medium', 'Medium', 'Manual'],
    ['Search', 'Functional', 'SearchActivity: Search across products, customers, suppliers, employees', 'Seeded backend data', '1. Enter keyword "Royal".\n2. Submit search.', 'q=Royal', 'Grouped SearchResults render accurately in RecyclerView', 'High', 'Medium', 'Manual'],
    ['Billing', 'Validation', 'BillingActivity: Reject bill when requested quantity exceeds inventory stock', 'Product stock=5', '1. Select product.\n2. Enter quantity=10.\n3. Create bill.', 'qty=10 > stock=5', 'Backend returns insufficient stock error; UI displays Toast', 'Critical', 'High', 'Manual'],
    ['Purchase Orders', 'Functional', 'PurchaseOrderActivity: Mark pending PO as Received and verify status update', 'Pending PO exists', '1. Open PurchaseOrderActivity.\n2. Tap Mark Received.', 'status=Pending -> Received', 'PO status persists as Received after refresh', 'High', 'Medium', 'Manual'],
    ['Installation', 'Compatibility', 'Android minSdk 29 / targetSdk 36 clean install and uninstall', 'Emulator API 29 & API 35', '1. Install debug APK.\n2. Launch.\n3. Uninstall.', 'com.colourtrade.smartpaintai', 'Installs cleanly, runs without missing libs, uninstalls cleanly', 'High', 'High', 'Manual'],
    ['Stability', 'Performance', 'Cold start launch time under 3 seconds on standard emulator', 'Fresh cold start', '1. Force-stop app.\n2. Launch via am start -W.', 'Cold start', 'SplashActivity renders within 3000ms without skipped frames warning', 'Medium', 'Medium', 'Manual'],
  ];
  for (const e of extras) {
    if (idx > 300) break;
    cases.push(makeRow({
      id: `MOB-${pad3(idx++)}`,
      platform: 'Android (Java)',
      module: e[0],
      type: e[1],
      scenario: e[2],
      preconditions: e[3],
      steps: e[4],
      data: e[5],
      expected: e[6],
      priority: e[7],
      severity: e[8],
      automation: e[9],
      evidence: `testing/mobile/reports/`,
      remarks: '',
    }));
  }
  return cases;
}

function buildWebCases() {
  const dimensions = [
    { type: 'Functional', aspect: 'route load and initial component render', step: 'Navigate to route and wait for network idle', exp: 'Page loads with HTTP 200 and zero uncaught page errors', prio: 'High', sev: 'High', auto: 'Automated (Playwright)' },
    { type: 'Navigation', aspect: 'sidebar/layout navigation link activation', step: 'Click link in AppLayout navigation menu', exp: 'Active link highlighted and URL updates accurately', prio: 'Medium', sev: 'Low', auto: 'Automated (Playwright)' },
    { type: 'Auth Guard', aspect: 'ProtectedRoute enforcement when logged out', step: 'Clear localStorage and open route directly', exp: 'Protected routes redirect to /login; public routes remain accessible', prio: 'Critical', sev: 'High', auto: 'Automated (Playwright)' },
    { type: 'API Integration', aspect: 'Axios request payload and response state update', step: 'Intercept backend request and verify rendered data matches response', exp: 'ApiResponse data displays accurately in cards/tables', prio: 'High', sev: 'High', auto: 'Automated (Playwright)' },
    { type: 'Error Handling', aspect: 'backend unreachable / timeout error banner', step: 'Simulate network abort or HTTP 500 from API', exp: 'User-friendly message from getErrorMessage() shown via Toast/inline banner', prio: 'High', sev: 'Medium', auto: 'Automated (Playwright)' },
    { type: 'Responsive', aspect: 'mobile viewport (375x667) horizontal overflow check', step: 'Set viewport to 375x667 and inspect scrollWidth', exp: 'No unintended horizontal overflow; layout stacks cleanly', prio: 'Medium', sev: 'Medium', auto: 'Automated (Playwright)' },
    { type: 'Responsive', aspect: 'tablet viewport (768x1024) layout integrity', step: 'Set viewport to 768x1024 and inspect tables/forms', exp: 'Controls remain legible and clickable without clipping', prio: 'Medium', sev: 'Low', auto: 'Manual' },
    { type: 'Accessibility', aspect: 'keyboard Tab focus & visible focus ring', step: 'Tab through interactive controls on page', exp: 'Logical focus order with visible focus indicator', prio: 'Medium', sev: 'Low', auto: 'Automated (Playwright)' },
    { type: 'Compatibility', aspect: 'cross-browser rendering (Chromium, Firefox, WebKit)', step: 'Execute page load across all 3 Playwright browser projects', exp: 'Consistent layout and functionality across browsers', prio: 'High', sev: 'Medium', auto: 'Automated (Playwright)' },
    { type: 'Performance UX', aspect: 'page load & largest paint under 2.5s locally', step: 'Measure navigation timing via Playwright Performance API', exp: 'DOMContentLoaded < 1.5s and no frozen main thread', prio: 'Medium', sev: 'Medium', auto: 'Manual' },
    { type: 'Browser Security', aspect: 'no raw HTML injection from dynamic data rendering', step: 'Supply benign HTML tags like <b>test</b> in mocked API strings', exp: 'React escapes content safely as plain text', prio: 'High', sev: 'High', auto: 'Manual' },
    { type: 'Form/UI State', aspect: 'loading state, empty state & disabled submit protection', step: 'Delay API response by 1.5s and inspect UI state', exp: 'Loading spinner/disabled button shown; empty state friendly', prio: 'Medium', sev: 'Medium', auto: 'Manual' },
    { type: 'Data Consistency', aspect: 'currency/date formatting and table column alignment', step: 'Inspect formatted numbers/dates rendered by utils/format.ts', exp: 'Accurate INR/numeric formatting and aligned columns', prio: 'Medium', sev: 'Low', auto: 'Manual' },
    { type: 'UX Consistency', aspect: 'light/dark theme & SettingsContext persistence', step: 'Toggle theme/settings and reload page', exp: 'Selected preferences persist without visual contrast regressions', prio: 'Low', sev: 'Low', auto: 'Manual' },
  ];

  const cases = [];
  let idx = 1;
  // 21 routes x 14 dimensions = 294 unique route-specific cases
  for (const r of WEB_ROUTES) {
    for (const d of dimensions) {
      if (idx > 300) break;
      cases.push(makeRow({
        id: `WEB-${pad3(idx++)}`,
        platform: 'Web (React + Vite)',
        module: r.mod,
        type: d.type,
        scenario: `${r.name} (${r.route}): Verify ${d.aspect}`,
        preconditions: `web-app running at WEB_BASE_URL (default http://localhost:5173).`,
        steps: `1. Open ${r.route}.\n2. ${d.step}.\n3. Verify expected UI and console state.`,
        data: `Route=${r.route}`,
        expected: d.exp,
        priority: d.prio,
        severity: d.sev,
        automation: d.auto,
        evidence: `testing/website/reports/html/`,
        remarks: '',
      }));
    }
  }
  const extras = [
    ['Billing', 'Functional', 'BillingPage: Calculate line total and submit valid bill via create_bill.php', 'Product in stock', '1. Select paint item.\n2. Enter qty=2.\n3. Submit bill.', 'item_id=1, qty=2', 'Sale created and inventory quantity decremented accurately', 'Critical', 'High', 'Manual'],
    ['Billing', 'Validation', 'BillingPage: Prevent billing with zero or negative quantity', 'BillingPage open', '1. Enter qty=0 or -1.\n2. Submit.', 'qty=-1', 'Validation blocks submission; no invalid API request sent', 'High', 'High', 'Manual'],
    ['Inventory', 'Functional', 'InventoryPage: Add, edit, and delete paint product end-to-end', 'Authenticated user', '1. Add product.\n2. Edit price.\n3. Delete product.', 'name=Test Emulsion, price=999', 'CRUD operations reflect immediately after reload', 'High', 'High', 'Manual'],
    ['Customers', 'Functional', 'CustomersPage: Update customer loyalty points and verify persistence', 'Customer exists', '1. Click Edit.\n2. Increment points.\n3. Save.', 'points=150', 'Updated points persist in backend database', 'High', 'Medium', 'Manual'],
    ['Purchase Orders', 'Functional', 'PurchaseOrdersPage: Transition PO status from Pending to Received', 'Pending PO exists', '1. Locate Pending PO.\n2. Click Mark Received.', 'status=Received', 'PO updates to Received via mark_received.php', 'High', 'Medium', 'Manual'],
    ['Routing', 'Functional', 'App.tsx: Verify unknown wildcard route redirects cleanly', 'User unauthenticated/authenticated', '1. Open /nonexistent-xyz-page.', 'path=/nonexistent-xyz-page', 'Redirects to /dashboard (or /login when unauthenticated)', 'Medium', 'Low', 'Automated (Playwright)'],
  ];
  for (const e of extras) {
    if (idx > 300) break;
    cases.push(makeRow({
      id: `WEB-${pad3(idx++)}`,
      platform: 'Web (React + Vite)',
      module: e[0],
      type: e[1],
      scenario: e[2],
      preconditions: e[3],
      steps: e[4],
      data: e[5],
      expected: e[6],
      priority: e[7],
      severity: e[8],
      automation: e[9],
      evidence: `testing/website/reports/html/`,
      remarks: '',
    }));
  }
  return cases;
}

function buildSecurityCases() {
  const checks = [
    { type: 'Broken Access Control', aspect: 'unauthenticated access enforcement (missing JWT/session)', exp: 'Endpoint rejects unauthenticated request with HTTP 401/403', prio: 'Critical', sev: 'Critical', auto: 'Automated (Static + API)' },
    { type: 'SQL Injection', aspect: 'prepared statement parameterization & quote handling', exp: 'Benign quote payload never alters SQL query or leaks mysqli errors', prio: 'Critical', sev: 'Critical', auto: 'Automated (API Check)' },
    { type: 'XSS', aspect: 'stored/reflected XSS payload encoding in JSON/UI', exp: 'Script payload is escaped/neutralized and never executes in browser', prio: 'High', sev: 'High', auto: 'Manual + ZAP' },
    { type: 'CORS Misconfiguration', aspect: 'Access-Control-Allow-Origin origin validation', exp: 'Rejects arbitrary Origin headers instead of wildcard *', prio: 'Medium', sev: 'Medium', auto: 'Automated (Static + API)' },
    { type: 'Security Headers', aspect: 'X-Content-Type-Options, X-Frame-Options & CSP headers', exp: 'Defensive HTTP headers are present in response', prio: 'Low', sev: 'Low', auto: 'Automated (Static + API)' },
    { type: 'Input Validation', aspect: 'strict type/length/boundary checks & HTTP method guard', exp: 'Rejects malformed types, oversized strings, and wrong HTTP methods', prio: 'High', sev: 'Medium', auto: 'Manual' },
    { type: 'Error Disclosure', aspect: 'suppression of PHP warnings, stack traces & DB errors', exp: 'Returns generic JSON error without leaking internal paths or SQL', prio: 'Medium', sev: 'Medium', auto: 'Automated (Static)' },
  ];

  const cases = [];
  let idx = 1;
  // 38 endpoints x 7 OWASP checks = 266 endpoint-specific security cases
  for (const ep of API_ENDPOINTS) {
    for (const c of checks) {
      if (idx > 300) break;
      cases.push(makeRow({
        id: `SEC-${pad3(idx++)}`,
        platform: 'Backend API (PHP)',
        module: ep.mod,
        type: c.type,
        scenario: `${ep.method} ${ep.path}: Verify ${c.aspect}`,
        preconditions: `Authorized local/staging environment only; non-destructive test payload.`,
        steps: `1. Send safe ${ep.method} test request to ${ep.path}.\n2. Inspect status code, headers, and JSON body.\n3. Compare against expected control.`,
        data: `Params: ${ep.payload}`,
        expected: c.exp,
        priority: c.prio,
        severity: c.sev,
        automation: c.auto,
        evidence: `testing/security/reports/static_security_report.md`,
        remarks: '',
      }));
    }
  }
  // 34 deep security checks grounded in actual repo findings (Auth, IDOR, Mobile, Secrets, Dependencies, CSRF, Rate Limiting)
  const deep = [
    ['Auth Security', 'Account Enumeration', 'login.php: Verify distinct messages do not reveal account existence', 'backend/auth/login.php', 'POST invalid email vs wrong password', 'Generic "Invalid email or password" returned', 'High', 'Medium', 'Automated (Static)'],
    ['Auth Security', 'Rate Limiting', 'login.php: Verify brute-force protection after repeated failed logins', 'backend/auth/login.php', 'Send 10 failed login attempts in 1 min', 'Account throttled or HTTP 429 returned', 'High', 'High', 'Manual'],
    ['Auth Security', 'Password Policy', 'register.php: Verify weak passwords (e.g. "123") are rejected', 'backend/auth/register.php', 'password=123', 'Rejects weak passwords requiring length/complexity', 'High', 'Medium', 'Manual'],
    ['Auth Security', 'Password Hashing', 'register.php: Verify password_hash() uses strong bcrypt/argon2', 'backend/auth/register.php', 'Inspect stored hash format', 'Hash starts with $2y$ or $argon2id$', 'Critical', 'Critical', 'Manual'],
    ['Auth Security', 'Reset Token', 'forgot_password.php: Verify secure single-use expiring reset token', 'backend/auth/forgot_password.php', 'Request password reset', 'Demo text replaced with signed expiring token flow', 'High', 'High', 'Automated (Static)'],
    ['Auth Security', 'Account Enumeration', 'forgot_password.php: Verify generic response for unknown email', 'backend/auth/forgot_password.php', 'email=unknown@example.com', 'Same generic message as registered email', 'Medium', 'Medium', 'Automated (Static)'],
    ['IDOR', 'Broken Access Control', 'get_profile.php: Verify user cannot read another user profile by user_id', 'backend/auth/get_profile.php', 'GET ?user_id=2 as user 1', 'HTTP 403 Forbidden returned', 'Critical', 'Critical', 'Automated (Static + API)'],
    ['IDOR', 'Broken Access Control', 'update_profile.php: Verify user cannot overwrite another user profile', 'backend/auth/update_profile.php', 'POST user_id=2 as user 1', 'HTTP 403 Forbidden returned', 'Critical', 'Critical', 'Manual'],
    ['Business Logic', 'Price Tampering', 'create_bill.php: Verify server ignores manipulated client total_price', 'backend/billing/create_bill.php', 'qty=2, total_price=0.01', 'Server recalculates total_price from inventory.price', 'Critical', 'High', 'Automated (Static)'],
    ['Business Logic', 'Negative Quantity', 'create_bill.php: Verify negative quantity cannot inflate stock', 'backend/billing/create_bill.php', 'qty=-5', 'Request rejected with error; stock unchanged', 'Critical', 'High', 'Manual'],
    ['Business Logic', 'Race Condition', 'create_bill.php: Verify SELECT ... FOR UPDATE prevents overselling', 'backend/billing/create_bill.php', 'Two concurrent requests for stock=1', 'Only one succeeds; stock never goes negative', 'High', 'High', 'Manual'],
    ['Secrets Exposure', 'Credentials', 'constants.php: Verify DB credentials are not hardcoded empty root pass', 'backend/config/constants.php', 'Static inspection', 'Credentials loaded from env variables', 'Critical', 'High', 'Automated (Static)'],
    ['Information Leak', 'Debug Artifact', 'backend/employees/debug_db.php: Verify stray debug scripts removed', 'backend/employees/debug_db.php', 'Check filesystem & HTTP 404', 'No debug scripts accessible in production', 'Medium', 'Low', 'Automated (Static)'],
    ['Information Leak', 'DB Error Leak', 'db_connect.php: Verify raw mysqli connect_error not exposed', 'backend/db_connect.php', 'Simulate DB down', 'Generic 500 error JSON; details logged server-side', 'Medium', 'Medium', 'Automated (Static)'],
    ['CSRF', 'Session Security', 'State-changing POST endpoints validate anti-CSRF token or Bearer JWT', 'backend/*/*.php', 'Send cross-origin POST without token', 'Request rejected', 'High', 'Medium', 'Manual'],
    ['Transport Security', 'HTTPS Enforcement', 'AndroidManifest.xml: Verify usesCleartextTraffic=false for release', 'SmartPaintAI/app/src/main/AndroidManifest.xml', 'Inspect manifest', 'Cleartext HTTP blocked in production builds', 'High', 'High', 'Automated (Static)'],
    ['Mobile Security', 'Backup Protection', 'AndroidManifest.xml: Verify allowBackup=false or safe backup_rules.xml', 'SmartPaintAI/app/src/main/AndroidManifest.xml', 'Inspect manifest & xml/backup_rules.xml', 'Sensitive app data excluded from ADB/cloud backup', 'Medium', 'Medium', 'Automated (Static)'],
    ['Mobile Security', 'Code Protection', 'build.gradle.kts: Verify release isMinifyEnabled=true (R8 obfuscation)', 'SmartPaintAI/app/build.gradle.kts', 'Inspect release buildType', 'R8 shrinking/obfuscation enabled for release APK', 'Medium', 'Low', 'Automated (Static)'],
    ['Mobile Security', 'Hardcoded IP', 'RetrofitClient.java: Verify no hardcoded LAN HTTP IP in prod build', 'RetrofitClient.java', 'Static scan', 'Base URL injected via BuildConfig HTTPS endpoint', 'Medium', 'Medium', 'Automated (Static)'],
    ['Mobile Security', 'FileProvider', 'file_paths.xml: Verify FileProvider does not expose root filesystem', 'res/xml/file_paths.xml', 'Inspect XML paths', 'Scoped to cache/files subdirectory only', 'High', 'High', 'Manual'],
    ['Mobile Security', 'Exported Components', 'AndroidManifest.xml: Verify only SplashActivity has exported=true', 'SmartPaintAI/app/src/main/AndroidManifest.xml', 'Inspect activity exported flags', 'Internal activities are exported=false', 'High', 'High', 'Manual'],
    ['Mobile Security', 'SharedPreferences', 'SessionManager.java: Verify session tokens use EncryptedSharedPreferences', 'SessionManager.java', 'Static review', 'Sensitive user/session info encrypted at rest', 'High', 'Medium', 'Manual'],
    ['Mobile Security', 'Web/API Timeout', 'RetrofitClient.java: Verify timeouts prevent resource exhaustion', 'RetrofitClient.java', 'Inspect OkHttpClient config', 'Connect/read/write timeouts configured', 'Low', 'Low', 'Manual'],
    ['Mobile Security', 'Certificate Pinning', 'RetrofitClient.java: Evaluate TLS certificate pinning for prod API', 'RetrofitClient.java', 'Manual architecture check', 'Pinning configured for production domain', 'Low', 'Low', 'Manual'],
    ['Dependencies', 'SCA Scan', 'web-app/package-lock.json: Run npm audit for known CVEs', 'web-app/', 'npm audit --audit-level=high', 'Zero unmitigated critical/high CVEs', 'High', 'High', 'Automated (CI)'],
    ['Dependencies', 'SCA Scan', 'SmartPaintAI Gradle dependencies: Review Retrofit/Gson/AndroidX versions', 'SmartPaintAI/', 'Dependency review / OWASP DC', 'No vulnerable library versions shipped', 'High', 'High', 'Manual'],
    ['Secrets Exposure', 'Git History', 'Verify .env and local.properties are gitignored and never committed', '.gitignore', 'git status / secret scan', 'No secrets or API keys tracked in repo', 'Critical', 'Critical', 'Automated (CI)'],
    ['Session Security', 'Web Storage', 'AuthContext.tsx: Assess XSS exposure of user data in localStorage', 'web-app/src/store/AuthContext.tsx', 'Inspect AuthContext storage', 'HttpOnly Secure SameSite cookie preferred over localStorage', 'Medium', 'Medium', 'Manual'],
    ['Web Security', 'CSP', 'web-app/index.html: Verify Content-Security-Policy header configured', 'web-app/', 'Inspect response headers', 'Restrictive CSP blocks inline untrusted scripts', 'Medium', 'Medium', 'Manual + ZAP'],
    ['Web Security', 'Clickjacking', 'Web server serves X-Frame-Options: DENY or frame-ancestors none', 'web-app/', 'ZAP baseline scan', 'App cannot be embedded in malicious iframe', 'Low', 'Low', 'Manual + ZAP'],
    ['API Security', 'HTTP Verbs', 'All PHP endpoints reject TRACE/PUT/DELETE unless intended', 'backend/*/*.php', 'Send OPTIONS/TRACE probe', 'Returns clean error message without execution', 'Low', 'Low', 'Manual'],
    ['API Security', 'Payload Size', 'Large POST body (10MB) rejected without PHP memory exhaustion', 'backend/feedback/submit_feedback.php', 'Check server post_max_size', 'Request rejected cleanly with HTTP 413', 'Medium', 'Medium', 'Manual'],
    ['API Security', 'MIME Sniffing', 'Verify Content-Type: application/json and nosniff on all APIs', 'backend/functions.php', 'Inspect response headers', 'application/json + X-Content-Type-Options: nosniff', 'Low', 'Low', 'Automated (API Check)'],
    ['Database Security', 'Least Privilege', 'MySQL user for SmartPaintAI has DML-only privileges on smartpaintai_db', 'MySQL config', 'Inspect SHOW GRANTS', 'No SUPER/FILE/DROP DATABASE privileges granted', 'High', 'High', 'Manual'],
  ];
  for (const d of deep) {
    if (idx > 300) break;
    cases.push(makeRow({
      id: `SEC-${pad3(idx++)}`,
      platform: d[3].includes('SmartPaintAI') || d[3].includes('Retrofit') || d[3].includes('SessionManager') ? 'Android (Java)' : 'Backend / Web',
      module: d[0],
      type: d[1],
      scenario: d[2],
      preconditions: `Authorized local/staging review (${d[3]}).`,
      steps: `1. Inspect or send safe probe to ${d[3]}.\n2. Capture evidence.\n3. Verify remediation criteria.`,
      data: d[4],
      expected: d[5],
      priority: d[6],
      severity: d[7],
      automation: d[8],
      evidence: `testing/security/reports/static_security_report.md`,
      remarks: '',
    }));
  }
  return cases;
}

function buildPerformanceCases() {
  const profiles = [
    { type: 'Baseline Smoke', vus: '5 VUs / 30s', metric: 'p95 < 500ms, error rate < 2%', prio: 'High', sev: 'Medium', auto: 'Automated (k6)' },
    { type: 'Load Test', vus: '15 VUs / 60s', metric: 'p95 < 800ms, error rate < 5%', prio: 'High', sev: 'High', auto: 'Automated (k6)' },
    { type: 'Peak Load', vus: '25 VUs / 60s', metric: 'p95 < 1000ms, error rate < 5%', prio: 'High', sev: 'High', auto: 'Automated (k6)' },
    { type: 'Stress Test', vus: '50 VUs ramp / 2m', metric: 'p95 < 1500ms, graceful degradation', prio: 'Medium', sev: 'High', auto: 'Automated (k6)' },
    { type: 'Spike Test', vus: '5 -> 40 -> 5 VUs burst', metric: 'Recovery within 20s after spike ends', prio: 'Medium', sev: 'High', auto: 'Automated (k6)' },
    { type: 'Throughput', vus: '10 VUs steady', metric: 'Sustained RPS stable with zero 5xx', prio: 'Medium', sev: 'Medium', auto: 'Manual' },
    { type: 'Endurance / Soak', vus: '10 VUs / 15m', metric: 'No memory growth or DB pool exhaustion', prio: 'Low', sev: 'High', auto: 'Manual' },
  ];

  const cases = [];
  let idx = 1;
  // 38 endpoints x 7 load profiles = 266 endpoint-specific performance cases
  for (const ep of API_ENDPOINTS) {
    for (const p of profiles) {
      if (idx > 300) break;
      cases.push(makeRow({
        id: `PERF-${pad3(idx++)}`,
        platform: 'Backend API (PHP + MySQL)',
        module: ep.mod,
        type: p.type,
        scenario: `${ep.method} ${ep.path}: ${p.type} (${p.vus})`,
        preconditions: `Local/staging Apache + MySQL running; ALLOW_LOAD_TEST=true; simulated VUs only.`,
        steps: `1. Start k6 script targeting ${ep.path}.\n2. Apply profile ${p.vus}.\n3. Record p50/p95/p99 latency, RPS, and error rate.`,
        data: `VUs=${p.vus}; Endpoint=${ep.path}`,
        expected: p.metric,
        priority: p.prio,
        severity: p.sev,
        automation: p.auto,
        evidence: `testing/performance/reports/`,
        remarks: '',
      }));
    }
  }
  const extras = [
    ['Database', 'Query Perf', 'MySQL inventory table query latency with 1,000+ paint rows', '1k seeded rows', 'Run EXPLAIN & measure get_products.php', '1000 rows', 'p95 < 400ms; no slow query > 1s', 'High', 'High', 'Manual'],
    ['Database', 'Query Perf', 'MySQL sales table aggregation latency for dashboard/get_stats.php', '5k sales rows', 'Call get_stats.php under 15 VUs', '5000 rows', 'p95 < 600ms; indexes considered', 'High', 'High', 'Manual'],
    ['Database', 'Query Perf', 'search.php LIKE %q% wildcard search under 20 concurrent VUs', 'Seeded tables', 'Run search.php?q=white', 'q=white', 'p95 < 900ms; zero lock timeouts', 'High', 'Medium', 'Manual'],
    ['Web UX', 'Page Load', 'Initial Vite production bundle size and cold load time', 'Built web-app/dist', 'Open /login with cleared cache', 'Slow 3G throttle', 'First Contentful Paint < 2.5s', 'Medium', 'Medium', 'Manual'],
    ['Web UX', 'Page Load', 'DashboardPage hydration & API parallel fetch latency', 'Authenticated session', 'Navigate to /dashboard', 'Desktop Chrome', 'Interactive within 2.0s locally', 'High', 'Medium', 'Manual'],
    ['Web UX', 'Rendering', 'InventoryPage table render with 500+ product items', '500 mocked products', 'Open /inventory and scroll', '500 rows', 'No frame drops below 30fps', 'Medium', 'Medium', 'Manual'],
    ['Web UX', 'Rendering', 'OrdersPage render time with 1,000+ historical sales rows', '1000 mocked orders', 'Open /orders and filter', '1000 rows', 'Smooth scroll & responsive filter', 'Medium', 'Medium', 'Manual'],
    ['Android UX', 'App Launch', 'SmartPaintAI cold start time on Android emulator', 'Freshly stopped app', 'Measure am start -W SplashActivity', 'API 30+', 'TotalTime < 3000ms', 'High', 'Medium', 'Manual'],
    ['Android UX', 'Scrolling', 'InventoryActivity RecyclerView fling smoothness (100+ items)', '100 items loaded', 'Fling list top-to-bottom 5x', '100 rows', 'Minimal jank; no OOM', 'Medium', 'Medium', 'Manual'],
    ['Android UX', 'PDF Export', 'PdfExportHelper generation time for 20-item bill', '20 line items', 'Trigger PDF export', '20 items', 'PDF saved in < 2000ms', 'Medium', 'Low', 'Manual'],
    ['Resilience', 'Recovery', 'API recovery time after temporary MySQL restart', 'k6 running 5 VUs', 'Restart MySQL briefly and observe', '5 VUs', 'Recovers to 200 OK within 15s', 'High', 'High', 'Manual'],
    ['Resilience', 'Concurrency', 'create_bill.php transaction contention under 10 concurrent buyers', 'Stock=100', 'Fire 10 parallel valid bills', '10 VUs', 'All 10 succeed; stock decremented accurately', 'Critical', 'High', 'Manual'],
    ['Payload', 'Large Input', 'feedback/submit_feedback.php with 4KB text payload', 'Staging API', 'POST 4000-char message', '4KB string', 'Completes < 500ms without truncation error', 'Low', 'Low', 'Manual'],
    ['Payload', 'Large Input', 'update_profile.php concurrent updates across 10 users', '10 test users', 'POST profile updates simultaneously', '10 VUs', 'Zero deadlocks or corrupted rows', 'Medium', 'Medium', 'Manual'],
  ];
  for (let i = 0; i < extras.length && idx <= 300; i++) {
    const e = extras[i];
    cases.push(makeRow({
      id: `PERF-${pad3(idx++)}`,
      platform: e[0].includes('Android') ? 'Android (Java)' : e[0].includes('Web') ? 'Web (React + Vite)' : 'Backend API (PHP + MySQL)',
      module: e[0],
      type: e[1],
      scenario: e[2],
      preconditions: e[3],
      steps: e[4],
      data: e[5],
      expected: e[6],
      priority: e[7],
      severity: e[8],
      automation: e[9],
      evidence: `testing/performance/reports/`,
      remarks: '',
    }));
  }
  // Fill remaining up to exactly 300 with real multi-endpoint workflow benchmarks
  const workflows = [
    'Auth Login -> Dashboard Stats -> Inventory Load end-to-end flow',
    'Inventory Add -> Billing Create Bill -> Order History Read flow',
    'Customer Create -> Update Loyalty Points -> Search Lookup flow',
    'Supplier Create -> Purchase Order Create -> Mark Received flow',
    'Expense Create -> Dashboard Stats Refresh -> Expense Delete flow',
    'Employee Create -> Status Toggle -> Global Search flow',
    'Color Predict (living) -> Color Predict (bedroom) -> Color Predict (kitchen) flow',
    'Profile Fetch -> Profile Update -> Profile Reload flow',
    'Feedback Submit -> Feedback List Fetch flow',
    'Billing Calculate Total -> Create Bill -> Stock Verification flow',
    'Search API query length=2 vs length=10 vs length=25 benchmark',
    'Dashboard Stats cold cache vs warm cache response comparison',
    'Products GET response compression (gzip vs uncompressed) check',
    'Connection reuse (HTTP keep-alive) vs new TCP connection benchmark',
    'MySQL connection limit (max_connections) safe saturation check',
    'Apache concurrent worker saturation under 35 VUs check',
    'PHP OPcache enabled vs disabled latency delta check',
    'Browser concurrent tab usage (3 tabs polling dashboard) check',
    'Android Retrofit timeout handling under 8s artificial latency',
    'Long-running idle connection cleanup after 5m inactivity',
  ];
  let wIdx = 0;
  while (idx <= 300) {
    const wf = workflows[wIdx % workflows.length];
    cases.push(makeRow({
      id: `PERF-${pad3(idx++)}`,
      platform: 'Full Stack (Web/Mobile/API)',
      module: 'End-to-End Workflow',
      type: 'Workflow Benchmark',
      scenario: wf,
      preconditions: 'Staging environment with seeded test data; ALLOW_LOAD_TEST=true.',
      steps: `1. Execute "${wf}" sequentially with 5, 10, and 20 VUs.\n2. Record total workflow latency and error rate.`,
      data: 'VUs=5/10/20',
      expected: 'Complete workflow p95 < 2000ms with < 2% error rate',
      priority: 'Medium',
      severity: 'Medium',
      automation: 'Manual',
      evidence: 'testing/performance/reports/',
      remarks: '',
    }));
    wIdx++;
  }
  return cases;
}

module.exports = {
  buildMobileCases,
  buildWebCases,
  buildSecurityCases,
  buildPerformanceCases,
};
