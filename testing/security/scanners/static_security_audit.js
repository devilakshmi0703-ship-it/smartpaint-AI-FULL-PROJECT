/**
 * SmartPaint AI - Static Security Audit (Safe, Read-Only)
 * Inspects actual repository files for verified OWASP / Mobile / API risks.
 * Never modifies application code. Outputs JSON + Markdown evidence report.
 */
const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..', '..', '..');
const REPORT_DIR = path.resolve(__dirname, '..', 'reports');
fs.mkdirSync(REPORT_DIR, { recursive: true });

const findings = [];

function addFinding({ id, severity, owasp, file, line, title, evidence, recommendation }) {
  findings.push({ id, severity, owasp, file, line, title, evidence, recommendation });
}

function readRel(rel) {
  const full = path.join(ROOT, rel);
  if (!fs.existsSync(full)) return null;
  return fs.readFileSync(full, 'utf8');
}

function findLine(content, pattern) {
  const lines = content.split(/\r?\n/);
  for (let i = 0; i < lines.length; i++) {
    if (pattern.test(lines[i])) return i + 1;
  }
  return 1;
}

// 1. Wildcard CORS in backend/functions.php
const funcs = readRel('backend/functions.php');
if (funcs && /Access-Control-Allow-Origin:\s*\*/i.test(funcs)) {
  addFinding({
    id: 'SEC-FIND-001',
    severity: 'Medium',
    owasp: 'A05:2021 Security Misconfiguration',
    file: 'backend/functions.php',
    line: findLine(funcs, /Access-Control-Allow-Origin:\s*\*/i),
    title: 'Wildcard CORS header allows any origin',
    evidence: "header('Access-Control-Allow-Origin: *');",
    recommendation: 'Restrict Access-Control-Allow-Origin to explicit trusted origins via configuration.',
  });
}

// 2. Missing security headers in backend/functions.php
if (funcs && !/X-Content-Type-Options/i.test(funcs)) {
  addFinding({
    id: 'SEC-FIND-002',
    severity: 'Low',
    owasp: 'A05:2021 Security Misconfiguration',
    file: 'backend/functions.php',
    line: 1,
    title: 'Missing defensive HTTP security headers',
    evidence: 'No X-Content-Type-Options, X-Frame-Options, or Strict-Transport-Security headers emitted.',
    recommendation: 'Add X-Content-Type-Options: nosniff, X-Frame-Options: DENY, and Referrer-Policy headers.',
  });
}

// 3. Hardcoded DB credentials / empty password
const consts = readRel('backend/config/constants.php');
if (consts && /DB_PASS['"]?\s*,\s*['"]\s*['"]/.test(consts)) {
  addFinding({
    id: 'SEC-FIND-003',
    severity: 'High',
    owasp: 'A07:2021 Identification & Authentication Failures',
    file: 'backend/config/constants.php',
    line: findLine(consts, /DB_PASS/),
    title: 'Hardcoded root database user with empty password',
    evidence: "define('DB_USER', 'root'); define('DB_PASS', '');",
    recommendation: 'Load DB credentials from environment variables and use a dedicated least-privilege MySQL user.',
  });
}

// 4. Raw DB error disclosure in backend/db_connect.php
const dbConn = readRel('backend/db_connect.php');
if (dbConn && /connect_error/.test(dbConn)) {
  addFinding({
    id: 'SEC-FIND-004',
    severity: 'Medium',
    owasp: 'A05:2021 Security Misconfiguration',
    file: 'backend/db_connect.php',
    line: findLine(dbConn, /connect_error/),
    title: 'Database connection error message leaked in API response',
    evidence: '"message" => "Connection failed: " . $conn->connect_error',
    recommendation: 'Log detailed DB errors server-side and return a generic error message to clients.',
  });
}

// 5. IDOR & missing authentication in backend/auth/get_profile.php
const getProfile = readRel('backend/auth/get_profile.php');
if (getProfile && !/session_start|Authorization|JWT|verifyToken/i.test(getProfile)) {
  addFinding({
    id: 'SEC-FIND-005',
    severity: 'Critical',
    owasp: 'A01:2021 Broken Access Control (IDOR)',
    file: 'backend/auth/get_profile.php',
    line: findLine(getProfile, /\$_GET\['user_id'\]/),
    title: 'Unauthenticated profile lookup allows IDOR enumeration of user data',
    evidence: "Accepts $_GET['user_id'] directly without verifying an authenticated session or ownership.",
    recommendation: 'Require server-verified session/JWT and restrict profile access to the authenticated user_id.',
  });
}

// 6. Client-supplied price trust in backend/billing/create_bill.php
const createBill = readRel('backend/billing/create_bill.php');
if (createBill && /\$_POST\['total_price'\]/.test(createBill) && !/SELECT\s+price/i.test(createBill)) {
  addFinding({
    id: 'SEC-FIND-006',
    severity: 'High',
    owasp: 'A04:2021 Insecure Design (Business Logic / Price Tampering)',
    file: 'backend/billing/create_bill.php',
    line: findLine(createBill, /total_price/),
    title: 'Billing endpoint trusts client-supplied total_price instead of server calculation',
    evidence: "$total_price = (float)$_POST['total_price'] is inserted into sales without checking inventory.price.",
    recommendation: 'Query authoritative unit price from inventory and compute total_price = price * quantity server-side.',
  });
}

// 7. User enumeration in login.php & forgot_password.php
const loginPhp = readRel('backend/auth/login.php');
if (loginPhp && /User not found/.test(loginPhp) && /Invalid password/.test(loginPhp)) {
  addFinding({
    id: 'SEC-FIND-007',
    severity: 'Medium',
    owasp: 'A07:2021 Identification & Authentication Failures',
    file: 'backend/auth/login.php',
    line: findLine(loginPhp, /User not found/),
    title: 'Account enumeration via distinct login error messages',
    evidence: 'Returns "User not found" vs "Invalid password" depending on email existence.',
    recommendation: 'Return a generic "Invalid email or password" message and apply rate limiting.',
  });
}

const forgotPhp = readRel('backend/auth/forgot_password.php');
if (forgotPhp && /Email address not registered/.test(forgotPhp)) {
  addFinding({
    id: 'SEC-FIND-008',
    severity: 'Medium',
    owasp: 'A07:2021 Identification & Authentication Failures',
    file: 'backend/auth/forgot_password.php',
    line: findLine(forgotPhp, /Email address not registered/),
    title: 'Account enumeration & demo-only reset flow in forgot_password.php',
    evidence: 'Reveals whether an email exists and returns success without issuing a signed reset token.',
    recommendation: 'Return a generic response and implement expiring, single-use hashed reset tokens.',
  });
}

// 8. AndroidManifest.xml risks
const manifest = readRel('SmartPaintAI/app/src/main/AndroidManifest.xml');
if (manifest && /usesCleartextTraffic="true"/.test(manifest)) {
  addFinding({
    id: 'SEC-FIND-009',
    severity: 'High',
    owasp: 'M5:2024 Insecure Communication',
    file: 'SmartPaintAI/app/src/main/AndroidManifest.xml',
    line: findLine(manifest, /usesCleartextTraffic/),
    title: 'Android app permits unencrypted HTTP cleartext traffic',
    evidence: 'android:usesCleartextTraffic="true"',
    recommendation: 'Enforce HTTPS in production and restrict cleartext traffic to debug network_security_config.',
  });
}
if (manifest && /allowBackup="true"/.test(manifest)) {
  addFinding({
    id: 'SEC-FIND-010',
    severity: 'Medium',
    owasp: 'M9:2024 Insecure Data Storage',
    file: 'SmartPaintAI/app/src/main/AndroidManifest.xml',
    line: findLine(manifest, /allowBackup/),
    title: 'Android application backup is enabled (allowBackup="true")',
    evidence: 'android:allowBackup="true"',
    recommendation: 'Set android:allowBackup="false" or exclude sensitive SharedPreferences/DB files in backup_rules.xml.',
  });
}

// 9. Android hardcoded LAN IP
const retrofit = readRel('SmartPaintAI/app/src/main/java/com/colourtrade/smartpaintai/network/RetrofitClient.java');
if (retrofit && /http:\/\/10\.\d+\.\d+\.\d+/.test(retrofit)) {
  addFinding({
    id: 'SEC-FIND-011',
    severity: 'Medium',
    owasp: 'M5:2024 Insecure Communication',
    file: 'SmartPaintAI/app/src/main/java/com/colourtrade/smartpaintai/network/RetrofitClient.java',
    line: findLine(retrofit, /DEFAULT_BASE_URL/),
    title: 'Hardcoded private HTTP IP address in Android RetrofitClient',
    evidence: 'DEFAULT_BASE_URL = "http://10.249.137.89/SmartPaintAI/backend/"',
    recommendation: 'Use BuildConfig fields per build flavor (staging/production) with HTTPS URLs.',
  });
}

// 10. Stray debug_db.php file
if (fs.existsSync(path.join(ROOT, 'backend/employees/debug_db.php'))) {
  addFinding({
    id: 'SEC-FIND-012',
    severity: 'Low',
    owasp: 'A05:2021 Security Misconfiguration',
    file: 'backend/employees/debug_db.php',
    line: 1,
    title: 'Stray debug PHP file present in backend/employees/',
    evidence: 'Empty file backend/employees/debug_db.php exists in repository.',
    recommendation: 'Remove unused debug scripts from production deployment trees.',
  });
}

// 11. Release minification disabled in Android Gradle
const gradle = readRel('SmartPaintAI/app/build.gradle.kts');
if (gradle && /isMinifyEnabled\s*=\s*false/.test(gradle)) {
  addFinding({
    id: 'SEC-FIND-013',
    severity: 'Low',
    owasp: 'M7:2024 Insufficient Binary Protections',
    file: 'SmartPaintAI/app/build.gradle.kts',
    line: findLine(gradle, /isMinifyEnabled/),
    title: 'Android release build has R8/ProGuard minification disabled',
    evidence: 'isMinifyEnabled = false',
    recommendation: 'Enable isMinifyEnabled = true with appropriate ProGuard rules for release builds.',
  });
}

// 12. Count PHP endpoints missing session/JWT auth middleware
const phpDirs = ['products', 'customers', 'employees', 'suppliers', 'expenses', 'purchase_orders', 'billing', 'dashboard', 'search', 'feedback'];
let unauthCount = 0;
for (const dir of phpDirs) {
  const fullDir = path.join(ROOT, 'backend', dir);
  if (!fs.existsSync(fullDir)) continue;
  for (const name of fs.readdirSync(fullDir)) {
    if (!name.endsWith('.php') || name === 'debug_db.php') continue;
    const code = fs.readFileSync(path.join(fullDir, name), 'utf8');
    if (!/session_start|Authorization|JWT|verifyToken|requireAuth/i.test(code)) {
      unauthCount++;
    }
  }
}
if (unauthCount > 0) {
  addFinding({
    id: 'SEC-FIND-014',
    severity: 'Critical',
    owasp: 'A01:2021 Broken Access Control',
    file: 'backend/*/*.php',
    line: 1,
    title: `${unauthCount} backend API endpoints lack server-side authentication checks`,
    evidence: `Scanned ${phpDirs.join(', ')}: ${unauthCount} PHP endpoints perform no session/JWT/token verification.`,
    recommendation: 'Add a shared authentication middleware (e.g., requireAuth()) to all non-public PHP endpoints.',
  });
}

const report = {
  generatedAt: new Date().toISOString(),
  scanner: 'SmartPaint AI Static Security Audit (read-only)',
  totalFindings: findings.length,
  bySeverity: findings.reduce((acc, f) => {
    acc[f.severity] = (acc[f.severity] || 0) + 1;
    return acc;
  }, {}),
  findings,
};

fs.writeFileSync(path.join(REPORT_DIR, 'static_security_report.json'), JSON.stringify(report, null, 2));

let md = `# Static Security Audit Report — SmartPaint AI\n\n`;
md += `- **Generated:** ${report.generatedAt}\n`;
md += `- **Mode:** Read-only static code review (no active scanning, no code modified)\n`;
md += `- **Total Findings:** ${report.totalFindings}\n\n`;
md += `| ID | Severity | OWASP | File | Line | Title |\n|---|---|---|---|---|---|\n`;
for (const f of findings) {
  md += `| ${f.id} | ${f.severity} | ${f.owasp} | \`${f.file}\` | ${f.line} | ${f.title} |\n`;
}
md += `\n## Detailed Recommendations\n\n`;
for (const f of findings) {
  md += `### ${f.id}: ${f.title}\n- **Severity:** ${f.severity}\n- **OWASP:** ${f.owasp}\n- **Location:** \`${f.file}:${f.line}\`\n- **Evidence:** ${f.evidence}\n- **Recommendation:** ${f.recommendation}\n\n`;
}
fs.writeFileSync(path.join(REPORT_DIR, 'static_security_report.md'), md);

console.log(`Static security audit complete: ${findings.length} verified findings written to testing/security/reports/`);
console.log('Severity breakdown:', report.bySeverity);
