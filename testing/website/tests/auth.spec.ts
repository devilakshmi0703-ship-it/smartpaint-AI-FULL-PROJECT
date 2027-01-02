import { test, expect } from '@playwright/test';
import { LoginPage } from '../pages/LoginPage';

test.describe('Authentication & Public Routes', () => {
  test('WEB-001: unauthenticated root redirects to /login', async ({ page }) => {
    await page.goto('/');
    await expect(page).toHaveURL(/\/login/);
  });

  test('WEB-002: login page renders email, password, and submit controls', async ({ page }) => {
    const login = new LoginPage(page);
    await login.goto();
    await login.expectLoaded();
  });

  test('WEB-003: empty login submission is blocked by HTML validation', async ({ page }) => {
    const login = new LoginPage(page);
    await login.goto();
    await login.submitButton.click();
    await expect(page).toHaveURL(/\/login/);
  });

  test('WEB-004: invalid email format triggers browser email validation', async ({ page }) => {
    const login = new LoginPage(page);
    await login.goto();
    await login.emailInput.fill('not-an-email');
    await login.passwordInput.fill('Secret123!');
    await login.submitButton.click();
    const valid = await login.emailInput.evaluate((el: HTMLInputElement) => el.checkValidity());
    expect(valid).toBe(false);
  });

  test('WEB-005: login sends POST /api/auth/login.php and handles success', async ({ page }) => {
    await page.route('**/auth/login.php', async (route) => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          status: 'success',
          message: 'Login successful',
          data: { id: 1, name: 'QA Tester', email: 'qa@example.com' },
        }),
      });
    });

    const login = new LoginPage(page);
    await login.goto();
    await login.login('qa@example.com', 'TestPass123!');
    await expect(page).toHaveURL(/\/dashboard/);
  });

  test('WEB-006: login handles invalid credentials error cleanly', async ({ page }) => {
    await page.route('**/auth/login.php', async (route) => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({ status: 'error', message: 'Invalid password' }),
      });
    });

    const login = new LoginPage(page);
    await login.goto();
    await login.login('qa@example.com', 'WrongPass');
    await expect(page.getByText(/invalid password/i)).toBeVisible();
    await expect(page).toHaveURL(/\/login/);
  });

  test('WEB-007: signup route is reachable and renders registration inputs', async ({ page }) => {
    await page.goto('/signup');
    await expect(page).toHaveURL(/\/signup/);
    await expect(page.locator('input[type="email"]')).toBeVisible();
    await expect(page.locator('input[type="password"]')).toBeVisible();
  });

  test('WEB-008: forgot-password route is reachable and handles reset request', async ({ page }) => {
    await page.route('**/auth/forgot_password.php', async (route) => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          status: 'success',
          message: 'Password reset link sent to your email (Demo)',
        }),
      });
    });
    await page.goto('/forgot-password');
    await page.locator('input[type="email"]').fill('qa@example.com');
    await page.locator('button[type="submit"]').click();
    await expect(page.getByText(/reset link sent/i)).toBeVisible();
  });

  test('WEB-009: protected route redirects unauthenticated user to /login', async ({ page }) => {
    for (const route of ['/dashboard', '/inventory', '/billing', '/customers', '/employees']) {
      await page.goto(route);
      await expect(page).toHaveURL(/\/login/);
    }
  });

  test('WEB-010: unknown route redirects to /login when unauthenticated', async ({ page }) => {
    await page.goto('/does-not-exist-route');
    await expect(page).toHaveURL(/\/login/);
  });
});
