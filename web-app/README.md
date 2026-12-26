# SmartPaint AI — Web Application

React + Vite + TypeScript web application providing full feature parity with the **SmartPaint AI** Android app, connected directly to the existing **XAMPP PHP REST APIs** (`C:\xampp\htdocs\SmartPaintAI\backend`) and shared **MySQL database** (`smartpaintai_db`).

No changes were made to the existing Android app, PHP backend, or MySQL schema.

---

## Tech Stack
- **Frontend**: React 18, TypeScript, Vite 6, Tailwind CSS 3
- **Routing**: React Router DOM v6 (protected routes)
- **Networking**: Axios (`application/x-www-form-urlencoded` matching PHP `$_POST` endpoints)
- **Icons**: Lucide React
- **Backend (unchanged)**: PHP REST APIs on XAMPP (`http://127.0.0.1/SmartPaintAI/backend`)
- **Database (unchanged)**: MySQL / MariaDB (`smartpaintai_db`)

---

## Project Structure
```text
web-app/
├── .env                  # VITE_API_BASE_URL=/api (Vite proxy in dev)
├── .env.example
├── vite.config.ts        # Proxies /api -> http://127.0.0.1/SmartPaintAI/backend
├── tailwind.config.js    # SmartPaint AI brand palette (#1A237E, #FF4081) & dark mode
└── src/
    ├── components/
    │   ├── charts/SimpleBarChart.tsx
    │   └── ui/           # Common.tsx, Modal.tsx
    ├── layouts/AppLayout.tsx
    ├── pages/            # Login, Signup, ForgotPassword, Dashboard, Inventory, Billing,
    │                     # Orders, Customers, Analytics, Suppliers, PurchaseOrders,
    │                     # Expenses, Employees, ColorPredictor, BusinessForecast,
    │                     # WallVisualizer, Search, Profile, Settings, Help, About
    ├── routes/ProtectedRoute.tsx
    ├── services/         # api.ts, endpoints.ts
    ├── store/            # AuthContext.tsx, SettingsContext.tsx, ToastContext.tsx
    ├── types/index.ts
    └── utils/            # aiEngines.ts, format.ts
```

---

## Android vs. Web Feature Parity

| Feature | Android | Web | Backend Endpoint(s) |
| :--- | :--- | :--- | :--- |
| Auth (Login / Signup / Forgot Password) | Yes | Yes | `auth/login.php`, `auth/register.php`, `auth/forgot_password.php` |
| Profile View & Edit | Yes | Yes | `auth/get_profile.php`, `auth/update_profile.php` |
| Live Dashboard KPIs & Alerts | Yes | Yes | `dashboard/get_stats.php` |
| Inventory CRUD + Search + Filters | Yes | Yes | `products/*.php` |
| Multi-Item Quick Bill + GST + Printable Invoice | Yes | Yes | `billing/create_bill.php` |
| Order History + Date Filters | Yes | Yes | `billing/get_orders.php` |
| Customers CRUD + Search | Yes | Yes | `customers/*.php` |
| Sales Analytics + Charts + CSV / Print PDF | Yes | Yes | `billing/get_orders.php`, `expenses/get_expenses.php` |
| Suppliers CRUD + Search | Yes | Yes | `suppliers/*.php` |
| Purchase Orders + Duplicate-Safe Receive | Yes | Yes | `purchase_orders/*.php` |
| Expenses CRUD | Yes | Yes | `expenses/*.php` |
| Staff Management CRUD | Yes | Yes | `employees/*.php` |
| Global Search (Debounced) | Yes | Yes | `search/search.php` |
| AI Color Predictor (Server + HSV Harmonies) | Yes | Yes | `prediction/color_predict.php` + `aiEngines.ts` |
| AI Business Forecast (OLS + EWMA) | Yes | Yes | `aiEngines.ts` on live sales & products |
| AI Wall Visualizer (Edge-Aware Canvas) | Yes | Yes | Client-side HTML5 Canvas (`WallVisualizerPage.tsx`) |
| Settings (Dark Mode, GST %, Invoice Prefix) | Yes | Yes | Client `localStorage` |
| Help & Support Feedback | Yes | Yes | `feedback/submit_feedback.php` |

---

## Environment Configuration
In `web-app/.env`:
```env
# Development (uses Vite proxy -> http://127.0.0.1/SmartPaintAI/backend)
VITE_API_BASE_URL=/api

# Production (if served separately from Apache)
# VITE_API_BASE_URL=http://localhost/SmartPaintAI/backend
```

---

## Running Locally
1. Start **Apache** and **MySQL** in XAMPP Control Panel.
2. Ensure `smartpaintai_db` is imported and `C:\xampp\htdocs\SmartPaintAI\backend` is accessible.
3. Install dependencies and start the Vite dev server:
   ```bash
   cd web-app
   npm install
   npm run dev
   ```
4. Open `http://localhost:5173` in your browser.

---

## Production Build
```bash
cd web-app
npm run build
npm run preview
```
Deploy the contents of `web-app/dist/` to any static web server or Apache `htdocs`, ensuring `VITE_API_BASE_URL` points to your live PHP backend URL.

---

## Known Limitations (Preserving Existing Backend Contracts)
- The current PHP CRUD endpoints only persist the core `schema.sql` columns (`inventory`: `name/color/price/quantity`, `customers`: `name/phone/points`, `employees`: `name/role/status`, `suppliers`: `name/contact/category`, `expenses`: `title/category/amount/date`, `billing/create_bill.php`: single line item per request). Extra Android SQLite-only fields (`brand`, `paint_size`, `color_code`, `email`, `address`, `invoice_no`) are not persisted on the PHP server unless the PHP endpoints are extended separately.
- `auth/login.php` does not issue JWT tokens or return a user role; session persistence uses `localStorage` matching Android's `SharedPreferences`.
- `auth/forgot_password.php` is a demo endpoint in the existing PHP backend.
- No SLM or RAG pipeline exists in the project; all AI features are deterministic algorithms (`ColorHarmonyEngine`, `BusinessForecastEngine`, `WallPainterEngine`) plus `prediction/color_predict.php`.
- Live end-to-end testing against a running XAMPP MySQL instance was not executed from this shell environment; verify API calls in your browser after starting Apache & MySQL.
