# SmartPaint AI — Testing & QA Automation Framework

Isolated, production-style testing framework covering the **Android app (`SmartPaintAI/`)**, **React/Vite web app (`web-app/`)**, and **PHP/MySQL backend API (`backend/`)** — without modifying any existing application source code, UI, or database schemas.

## Directory Structure

```text
testing/
├── mobile/
│   ├── config/appium_config.py           # Appium 2.x + UiAutomator2 capabilities
│   ├── tests/test_smartpaint_smoke.py    # Executable smoke, lifecycle & rotation tests
│   └── reports/                          # Mobile execution outputs
├── website/
│   ├── config/playwright.config.ts       # Playwright multi-browser config (Chromium/Firefox/WebKit/Mobile)
│   ├── pages/                            # Page Object Models (LoginPage, AppShellPage)
│   ├── tests/                            # Auth, navigation, API integration, responsive & a11y specs
│   └── reports/                          # HTML, JSON & JUnit XML reports
├── security/
│   ├── scanners/
│   │   ├── static_security_audit.js      # Read-only code audit (14 verified findings)
│   │   └── api_security_checks.js        # Safe non-destructive HTTP security checks
│   ├── configurations/zap-baseline.conf  # OWASP ZAP passive baseline rules
│   └── reports/                          # static_security_report.{json,md}
├── performance/
│   ├── scripts/
│   │   ├── api_smoke.js                  # 5 VUs / 30s smoke test
│   │   ├── api_load.js                   # Gradual ramp up to 25 VUs (guarded)
│   │   ├── api_stress.js                 # Ramp up to 50 VUs (guarded)
│   │   └── api_spike.js                  # Burst 5->40->5 VUs (guarded)
│   └── reports/                          # k6 JSON summary outputs
├── test-cases/
│   ├── Complete_Software_Testing_Suite.xlsx  # 1,200 unique test cases + formula dashboard
│   ├── test_data_builders.js                 # Project-specific case generators
│   ├── generate_excel.js                     # ExcelJS workbook generator
│   └── validate_suite.js                     # Workbook structure/formula/ID validator
├── documentation/
│   └── ARCHITECTURE_SUMMARY.md           # Discovered architecture & defect log
├── .env.example                          # Environment variables template
├── package.json                          # Isolated test dependencies & npm scripts
└── README.md
```

## Excel Test Case Suite (`Complete_Software_Testing_Suite.xlsx`)

| Worksheet | Test Cases | ID Range | Initial Status |
|---|---|---|---|
| Mobile Application Testing | 300 | `MOB-001` – `MOB-300` | `Not Executed` |
| Website Testing | 300 | `WEB-001` – `WEB-300` | `Not Executed` |
| Security Testing | 300 | `SEC-001` – `SEC-300` | `Not Executed` |
| Load and Performance Testing | 300 | `PERF-001` – `PERF-300` | `Not Executed` |
| Summary Dashboard | Formula KPIs | — | Auto-calculated |
| **Total** | **1,200** | **1,200 unique IDs** | |

Includes frozen headers, auto-filters, data-validation dropdowns (`Execution Status`, `Priority`, `Severity`), conditional formatting, and formula-driven pass rate / progress indicators.

## Setup & Commands

```bash
cd testing
npm install
cp .env.example .env
```

### Generate & Validate Excel Suite
```bash
npm run generate:excel
npm run validate:suite
```

### Website Automation (Playwright)
```bash
npx playwright install chromium
# Terminal 1: cd ../web-app && npm run dev
# Terminal 2:
npm run test:web
npm run test:web:report
```

### Mobile Automation (Appium + Android Emulator)
Requires Appium 2.x, UiAutomator2 driver, Python 3.11+, Android emulator (API 29+), and a compiled debug APK.
```bash
pip install Appium-Python-Client pytest
appium
pytest mobile/tests/test_smartpaint_smoke.py -v
```

### Security Testing (Safe / Authorized Only)
```bash
# Read-only static audit (works offline, no backend required)
npm run test:security:static

# Live non-destructive HTTP checks (local/staging ONLY)
ALLOW_ACTIVE_SECURITY_SCAN=true API_BASE_URL=http://127.0.0.1/SmartPaintAI/backend npm run test:security:api
```

### Performance Testing (k6 — Local/Staging Only)
Install [k6](https://k6.io/docs/get-started/installation/), then:
```bash
API_BASE_URL=http://127.0.0.1/SmartPaintAI/backend npm run test:perf:smoke
ALLOW_LOAD_TEST=true API_BASE_URL=http://127.0.0.1/SmartPaintAI/backend npm run test:perf:load
ALLOW_LOAD_TEST=true API_BASE_URL=http://127.0.0.1/SmartPaintAI/backend npm run test:perf:stress
ALLOW_LOAD_TEST=true API_BASE_URL=http://127.0.0.1/SmartPaintAI/backend npm run test:perf:spike
```

## GitHub Actions Workflows

1. **Mobile Application Automated Testing** (`.github/workflows/mobile-tests.yml`)
2. **Website Automated Testing** (`.github/workflows/website-tests.yml`)
3. **Security and Vulnerability Testing** (`.github/workflows/security-tests.yml`)
4. **Load and Performance Testing** (`.github/workflows/performance-tests.yml`) — manual `workflow_dispatch` only.

## Known Limitations
- Local environment during generation had Node.js v24 + npm, without Java, PHP, k6, Appium, or an Android emulator.
- Accordingly, **only the static security audit and Excel suite generation/validation were executed locally**; Playwright runtime, Appium emulator tests, live API security probes, and k6 load tests are configured and ready for local/CI execution.
- All unexecuted cases remain honestly marked `Not Executed` in the workbook.
