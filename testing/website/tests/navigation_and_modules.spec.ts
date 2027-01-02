import { test, expect } from '@playwright/test';
import { AppShellPage } from '../pages/AppShellPage';

const PROTECTED_ROUTES = [
  '/dashboard',
  '/inventory',
  '/billing',
  '/orders',
  '/customers',
  '/analytics',
  '/suppliers',
  '/purchase-orders',
  '/expenses',
  '/employees',
  '/ai/color-predictor',
  '/ai/business-forecast',
  '/ai/wall-visualizer',
  '/search',
  '/profile',
  '/settings',
  '/help',
  '/about',
];

test.describe('Authenticated Module Navigation & API Integration', () => {
  test.beforeEach(async ({ page }) => {
    const shell = new AppShellPage(page);
    await shell.seedAuthenticatedSession();

    // Safe mocked API responses for deterministic CI execution
    await page.route('**/dashboard/get_stats.php', (r) =>
      r.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          status: 'success',
          message: 'OK',
          data: { total_products: 12, total_customers: 8, total_sales: 45000, low_stock_count: 2 },
        }),
      })
    );
    await page.route('**/products/get_products.php', (r) =>
      r.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          status: 'success',
          message: 'OK',
          data: [{ id: 1, name: 'Royal Emulsion', color: 'Ivory', price: 1250, quantity: 20 }],
        }),
      })
    );
    await page.route('**/customers/get_customers.php', (r) =>
      r.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          status: 'success',
          message: 'OK',
          data: [{ id: 1, name: 'Arun Kumar', phone: '9876543210', points: 120 }],
        }),
      })
    );
    await page.route('**/employees/get_employees.php', (r) =>
      r.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          status: 'success',
          message: 'OK',
          data: [{ id: 1, name: 'Priya S', role: 'Cashier', status: 'Active' }],
        }),
      })
    );
    await page.route('**/suppliers/get_suppliers.php', (r) =>
      r.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          status: 'success',
          message: 'OK',
          data: [{ id: 1, name: 'Apex Coatings', contact: '9000011111', category: 'Exterior' }],
        }),
      })
    );
    await page.route('**/expenses/get_expenses.php', (r) =>
      r.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          status: 'success',
          message: 'OK',
          data: [{ id: 1, title: 'Shop Rent', category: 'Fixed', amount: 15000, date: '2026-12-01' }],
        }),
      })
    );
    await page.route('**/purchase_orders/get_orders.php', (r) =>
      r.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          status: 'success',
          message: 'OK',
          data: [
            {
              id: 1,
              supplier_name: 'Apex Coatings',
              item_name: 'Primer 20L',
              quantity: 10,
              total_cost: 8000,
              order_date: '2026-12-10',
              status: 'Pending',
            },
          ],
        }),
      })
    );
    await page.route('**/billing/get_orders.php', (r) =>
      r.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          status: 'success',
          message: 'OK',
          data: [{ id: 1, item_name: 'Royal Emulsion', quantity: 2, total_price: 2500, sale_date: '2026-12-15 10:00:00' }],
        }),
      })
    );
    await page.route('**/auth/get_profile.php*', (r) =>
      r.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          status: 'success',
          message: 'OK',
          data: {
            id: 1,
            name: 'QA Test User',
            email: 'qa.tester@example.com',
            shop_name: 'QA Paint Store',
            contact_no: '9999999999',
            gst_no: '27AAAAA0000A1Z5',
            location: 'Test City',
          },
        }),
      })
    );
  });

  for (const route of PROTECTED_ROUTES) {
    test(`Route ${route} loads without console errors or crash`, async ({ page }) => {
      const errors: string[] = [];
      page.on('pageerror', (err) => errors.push(err.message));
      await page.goto(route);
      await expect(page).toHaveURL(new RegExp(route.replace(/\//g, '\\/')));
      await expect(page.locator('body')).not.toBeEmpty();
      expect(errors, `Uncaught page errors on ${route}`).toEqual([]);
    });
  }
});
