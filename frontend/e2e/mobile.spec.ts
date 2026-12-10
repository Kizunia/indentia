import { expect, test } from "@playwright/test";
import { addItem, login, shot } from "./helpers";

// 375 px wide: no sideways page scroll, the main flows still work.
const noSidewaysScroll = (page: import("@playwright/test").Page) =>
  page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth);

test.describe("phone layout", () => {
  test("login and list", async ({ page }, info) => {
    await page.context().clearCookies();
    await page.goto("/login");
    await shot(page, info, "01-login");
    await login(page, "admin");
    expect(await noSidewaysScroll(page)).toBeLessThanOrEqual(1);
    await shot(page, info, "30-list");
  });

  test("new indent form fits and adds a line", async ({ page }, info) => {
    await login(page, "employee1");
    await page.goto("/indents/new");
    expect(await noSidewaysScroll(page)).toBeLessThanOrEqual(1);
    await shot(page, info, "10-new-indent", { full: true });
    await addItem(page, "Ball Bearing", "3");
    await expect(page.getByText("Current item list (1)")).toBeVisible();
    expect(await noSidewaysScroll(page)).toBeLessThanOrEqual(1);
  });

  test("detail page fits", async ({ page }, info) => {
    await login(page, "admin");
    await page.locator("tbody a").first().click();
    await expect(page.getByText("Indent Details")).toBeVisible();
    expect(await noSidewaysScroll(page)).toBeLessThanOrEqual(1);
    await shot(page, info, "24-detail", { full: true });
  });
});
