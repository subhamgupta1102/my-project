import { test, expect } from '@playwright/test';

test('Create Ticket', async ({ page }) => {
  await page.goto('http://localhost:4200');

  await page.getByPlaceholder('Username').fill('admin');
  await page.getByPlaceholder('Password').fill('admin123');

  await page.getByRole('button', { name: 'Login' }).click();

  await page.getByText('Tickets').click();

  await page.getByRole('button', { name: 'Create Ticket' }).click();

  await page.fill('#subject', 'Playwright Test');

  await page.click('button[type="submit"]');

  await expect(page.getByText('Ticket Created')).toBeVisible();
});
