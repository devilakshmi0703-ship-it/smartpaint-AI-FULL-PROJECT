# SmartPaint AI — Architecture Summary & Defect Log

## 1. Detected Technology Stack

| Layer | Directory | Technology | Key Details |
|---|---|---|---|
| **Android Mobile App** | `SmartPaintAI/` | Java 11, Android SDK (`minSdk=29`, `targetSdk=36`), Retrofit 2, Gson, OkHttp, Material, SQLite | Package `com.colourtrade.smartpaintai`; 26 activities; launcher `SplashActivity` |
| **Web Frontend** | `web-app/` | React 18.3, TypeScript 5.7, Vite 6.0, Tailwind CSS 3.4, React Router 6, Axios | 21 routes (`3` public, `18` protected via `ProtectedRoute`); duplicate copy also exists at `SmartPaintAI/web-app/` |
| **Backend API** | `backend/` | PHP (`mysqli`), MySQL (`smartpaintai_db`) | 38+ PHP endpoints across `auth`, `billing`, `customers`, `dashboard`, `employees`, `expenses`, `feedback`, `prediction`, `products`, `purchase_orders`, `search`, `suppliers` |
| **Repository** | Root | GitHub (`devilakshmi0703-ship-it/smartpaint-AI-FULL-PROJECT`, branch `main`) | Note: `backend/.git` also exists locally pointing to a separate `Backend.git` repo |

## 2. Database Schema (`backend/schema.sql`)
Tables: `inventory`, `customers`, `sales`, `employees`, `suppliers`, `users`, `expenses`, `purchase_orders`, `feedback`.

## 3. Verified Security Defects (Do NOT silently alter app code)
See full evidence report at `testing/security/reports/static_security_report.md` (14 findings: **2 Critical, 3 High, 6 Medium, 3 Low**):
- **Critical:** Missing authentication/JWT middleware across backend CRUD endpoints; unauthenticated IDOR on `backend/auth/get_profile.php?user_id=...`
- **High:** Hardcoded `root` with empty DB password (`backend/config/constants.php`); client-supplied `total_price` trusted in `backend/billing/create_bill.php`; `android:usesCleartextTraffic="true"` in `AndroidManifest.xml`
- **Medium:** Wildcard CORS (`*`); DB `connect_error` disclosure; user enumeration in `login.php` and `forgot_password.php`; `android:allowBackup="true"`; hardcoded LAN IP `http://10.249.137.89/SmartPaintAI/backend/` in `RetrofitClient.java`
- **Low:** Missing defensive HTTP security headers; stray empty `backend/employees/debug_db.php`; `isMinifyEnabled = false` in release Gradle build
