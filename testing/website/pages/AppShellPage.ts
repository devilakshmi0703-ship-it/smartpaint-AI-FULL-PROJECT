import { Page, Locator, expect } from '@playwright/test';

export class AppShellPage {
  readonly page: Page;
  readonly mainContent: Locator;
  readonly sidebarLinks: Locator;

  constructor(page: Page) {
    this.page = page;
    this.mainContent = page.locator('main');
    this.sidebarLinks = page.locator('nav a');
  }

  async seedAuthenticatedSession() {
    await this.page.addInitScript(() => {
      localStorage.setItem(
        'smartpaint_user',
        JSON.stringify({
          id: 1,
          name: 'QA Test User',
          email: 'qa.tester@example.com',
          shop_name: 'QA Paint Store',
          contact_no: '9999999999',
          gst_no: '27AAAAA0000A1Z5',
          location: 'Test City',
        })
      );
    });
  }

  async gotoRoute(route: string) {
    await this.page.goto(route);
    await expect(this.page).toHaveURL(new RegExp(route.replace(/\//g, '\\/')));
  }
}
