# Static Security Audit Report — SmartPaint AI

- **Generated:** 2027-01-02T14:02:00.763Z
- **Mode:** Read-only static code review (no active scanning, no code modified)
- **Total Findings:** 14

| ID | Severity | OWASP | File | Line | Title |
|---|---|---|---|---|---|
| SEC-FIND-001 | Medium | A05:2021 Security Misconfiguration | `backend/functions.php` | 6 | Wildcard CORS header allows any origin |
| SEC-FIND-002 | Low | A05:2021 Security Misconfiguration | `backend/functions.php` | 1 | Missing defensive HTTP security headers |
| SEC-FIND-003 | High | A07:2021 Identification & Authentication Failures | `backend/config/constants.php` | 7 | Hardcoded root database user with empty password |
| SEC-FIND-004 | Medium | A05:2021 Security Misconfiguration | `backend/db_connect.php` | 8 | Database connection error message leaked in API response |
| SEC-FIND-005 | Critical | A01:2021 Broken Access Control (IDOR) | `backend/auth/get_profile.php` | 6 | Unauthenticated profile lookup allows IDOR enumeration of user data |
| SEC-FIND-006 | High | A04:2021 Insecure Design (Business Logic / Price Tampering) | `backend/billing/create_bill.php` | 9 | Billing endpoint trusts client-supplied total_price instead of server calculation |
| SEC-FIND-007 | Medium | A07:2021 Identification & Authentication Failures | `backend/auth/login.php` | 26 | Account enumeration via distinct login error messages |
| SEC-FIND-008 | Medium | A07:2021 Identification & Authentication Failures | `backend/auth/forgot_password.php` | 22 | Account enumeration & demo-only reset flow in forgot_password.php |
| SEC-FIND-009 | High | M5:2024 Insecure Communication | `SmartPaintAI/app/src/main/AndroidManifest.xml` | 16 | Android app permits unencrypted HTTP cleartext traffic |
| SEC-FIND-010 | Medium | M9:2024 Insecure Data Storage | `SmartPaintAI/app/src/main/AndroidManifest.xml` | 10 | Android application backup is enabled (allowBackup="true") |
| SEC-FIND-011 | Medium | M5:2024 Insecure Communication | `SmartPaintAI/app/src/main/java/com/colourtrade/smartpaintai/network/RetrofitClient.java` | 13 | Hardcoded private HTTP IP address in Android RetrofitClient |
| SEC-FIND-012 | Low | A05:2021 Security Misconfiguration | `backend/employees/debug_db.php` | 1 | Stray debug PHP file present in backend/employees/ |
| SEC-FIND-013 | Low | M7:2024 Insufficient Binary Protections | `SmartPaintAI/app/build.gradle.kts` | 23 | Android release build has R8/ProGuard minification disabled |
| SEC-FIND-014 | Critical | A01:2021 Broken Access Control | `backend/*/*.php` | 1 | 32 backend API endpoints lack server-side authentication checks |

## Detailed Recommendations

### SEC-FIND-001: Wildcard CORS header allows any origin
- **Severity:** Medium
- **OWASP:** A05:2021 Security Misconfiguration
- **Location:** `backend/functions.php:6`
- **Evidence:** header('Access-Control-Allow-Origin: *');
- **Recommendation:** Restrict Access-Control-Allow-Origin to explicit trusted origins via configuration.

### SEC-FIND-002: Missing defensive HTTP security headers
- **Severity:** Low
- **OWASP:** A05:2021 Security Misconfiguration
- **Location:** `backend/functions.php:1`
- **Evidence:** No X-Content-Type-Options, X-Frame-Options, or Strict-Transport-Security headers emitted.
- **Recommendation:** Add X-Content-Type-Options: nosniff, X-Frame-Options: DENY, and Referrer-Policy headers.

### SEC-FIND-003: Hardcoded root database user with empty password
- **Severity:** High
- **OWASP:** A07:2021 Identification & Authentication Failures
- **Location:** `backend/config/constants.php:7`
- **Evidence:** define('DB_USER', 'root'); define('DB_PASS', '');
- **Recommendation:** Load DB credentials from environment variables and use a dedicated least-privilege MySQL user.

### SEC-FIND-004: Database connection error message leaked in API response
- **Severity:** Medium
- **OWASP:** A05:2021 Security Misconfiguration
- **Location:** `backend/db_connect.php:8`
- **Evidence:** "message" => "Connection failed: " . $conn->connect_error
- **Recommendation:** Log detailed DB errors server-side and return a generic error message to clients.

### SEC-FIND-005: Unauthenticated profile lookup allows IDOR enumeration of user data
- **Severity:** Critical
- **OWASP:** A01:2021 Broken Access Control (IDOR)
- **Location:** `backend/auth/get_profile.php:6`
- **Evidence:** Accepts $_GET['user_id'] directly without verifying an authenticated session or ownership.
- **Recommendation:** Require server-verified session/JWT and restrict profile access to the authenticated user_id.

### SEC-FIND-006: Billing endpoint trusts client-supplied total_price instead of server calculation
- **Severity:** High
- **OWASP:** A04:2021 Insecure Design (Business Logic / Price Tampering)
- **Location:** `backend/billing/create_bill.php:9`
- **Evidence:** $total_price = (float)$_POST['total_price'] is inserted into sales without checking inventory.price.
- **Recommendation:** Query authoritative unit price from inventory and compute total_price = price * quantity server-side.

### SEC-FIND-007: Account enumeration via distinct login error messages
- **Severity:** Medium
- **OWASP:** A07:2021 Identification & Authentication Failures
- **Location:** `backend/auth/login.php:26`
- **Evidence:** Returns "User not found" vs "Invalid password" depending on email existence.
- **Recommendation:** Return a generic "Invalid email or password" message and apply rate limiting.

### SEC-FIND-008: Account enumeration & demo-only reset flow in forgot_password.php
- **Severity:** Medium
- **OWASP:** A07:2021 Identification & Authentication Failures
- **Location:** `backend/auth/forgot_password.php:22`
- **Evidence:** Reveals whether an email exists and returns success without issuing a signed reset token.
- **Recommendation:** Return a generic response and implement expiring, single-use hashed reset tokens.

### SEC-FIND-009: Android app permits unencrypted HTTP cleartext traffic
- **Severity:** High
- **OWASP:** M5:2024 Insecure Communication
- **Location:** `SmartPaintAI/app/src/main/AndroidManifest.xml:16`
- **Evidence:** android:usesCleartextTraffic="true"
- **Recommendation:** Enforce HTTPS in production and restrict cleartext traffic to debug network_security_config.

### SEC-FIND-010: Android application backup is enabled (allowBackup="true")
- **Severity:** Medium
- **OWASP:** M9:2024 Insecure Data Storage
- **Location:** `SmartPaintAI/app/src/main/AndroidManifest.xml:10`
- **Evidence:** android:allowBackup="true"
- **Recommendation:** Set android:allowBackup="false" or exclude sensitive SharedPreferences/DB files in backup_rules.xml.

### SEC-FIND-011: Hardcoded private HTTP IP address in Android RetrofitClient
- **Severity:** Medium
- **OWASP:** M5:2024 Insecure Communication
- **Location:** `SmartPaintAI/app/src/main/java/com/colourtrade/smartpaintai/network/RetrofitClient.java:13`
- **Evidence:** DEFAULT_BASE_URL = "http://10.249.137.89/SmartPaintAI/backend/"
- **Recommendation:** Use BuildConfig fields per build flavor (staging/production) with HTTPS URLs.

### SEC-FIND-012: Stray debug PHP file present in backend/employees/
- **Severity:** Low
- **OWASP:** A05:2021 Security Misconfiguration
- **Location:** `backend/employees/debug_db.php:1`
- **Evidence:** Empty file backend/employees/debug_db.php exists in repository.
- **Recommendation:** Remove unused debug scripts from production deployment trees.

### SEC-FIND-013: Android release build has R8/ProGuard minification disabled
- **Severity:** Low
- **OWASP:** M7:2024 Insufficient Binary Protections
- **Location:** `SmartPaintAI/app/build.gradle.kts:23`
- **Evidence:** isMinifyEnabled = false
- **Recommendation:** Enable isMinifyEnabled = true with appropriate ProGuard rules for release builds.

### SEC-FIND-014: 32 backend API endpoints lack server-side authentication checks
- **Severity:** Critical
- **OWASP:** A01:2021 Broken Access Control
- **Location:** `backend/*/*.php:1`
- **Evidence:** Scanned products, customers, employees, suppliers, expenses, purchase_orders, billing, dashboard, search, feedback: 32 PHP endpoints perform no session/JWT/token verification.
- **Recommendation:** Add a shared authentication middleware (e.g., requireAuth()) to all non-public PHP endpoints.

