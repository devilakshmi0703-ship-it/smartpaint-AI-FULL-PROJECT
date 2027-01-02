import { test, expect } from '@playwright/test';

test.describe('Responsive Layout, Accessibility & Browser Security Basics', () => {
  test('WEB-251: login page has no horizontal overflow on mobile viewport (375x667)', async ({ page }) => {
    await page.setViewportSize({ width: 375, height: 667 });
    await page.goto('/login');
    const overflow = await page.evaluate(
      () => document.documentElement.scrollWidth > document.documentElement.clientWidth
    );
    expect(overflow).toBe(false);
  });

  test('WEB-252: login password field masks characters (type=password)', async ({ page }) => {
    await page.goto('/login');
    await expect(page.locator('input[type="password"]')).toHaveAttribute('type', 'password');
  });

  test('WEB-253: app sets proper document title', async ({ page }) => {
    await page.goto('/login');
    const title = await page.title();
    expect(title.trim().length).toBeGreaterThan(0);
  });

  test('WEB-254: keyboard Tab moves focus across login form controls', async ({ page }) => {
    await page.goto('/login');
    await page.keyboard.press('Tab');
    const tag = await page.evaluate(() => document.activeElement?.tagName || '');
    expect(['INPUT', 'BUTTON', 'A']).toContain(tag);
  });
});
