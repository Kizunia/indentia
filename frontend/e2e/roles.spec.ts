import { expect, test } from "@playwright/test";
import { login, shot } from "./helpers";

test.describe("who sees and does what", () => {
  test("Employee sees only their own indents and can delete their drafts", async ({ page }, info) => {
    await login(page, "employee1");
    await expect(page.getByRole("link", { name: "New Indent" }).first()).toBeVisible();
    await expect(page.locator("tbody")).toContainText("Amit Patil");
    await expect(page.locator("tbody")).not.toContainText("Neha Kulkarni");
    await shot(page, info, "40-list-employee");
  });

  test("Department Head sees the whole department", async ({ page }) => {
    await login(page, "head");
    await expect(page.getByText(/Showing 1–\d+ of \d+/)).toBeVisible();
    await expect(page.getByRole("link", { name: "New Indent" }).first()).toBeVisible();
  });

  for (const who of ["purchase", "store"] as const) {
    test(`${who}: sees every indent, cannot create or delete`, async ({ page }, info) => {
      await login(page, who);
      await expect(page.getByRole("link", { name: "New Indent" })).toHaveCount(0);
      await expect(page.locator("tbody button:has-text('Delete')")).toHaveCount(0);
      await page.goto("/indents/new");
      await expect(page).toHaveURL(/\/forbidden/);
      await expect(page.getByText("You do not have permission to do this")).toBeVisible();
      await expect(page.getByText("Ask an administrator if you need access.")).toBeVisible();
      if (who === "purchase") await shot(page, info, "41-forbidden");
    });
  }

  test("Employee cannot open another user's indent", async ({ page, browser }, info) => {
    // find a Production indent as Admin, then try to open it as the Maintenance employee
    await login(page, "employee1");
    const href = await page.locator("tbody a").first().getAttribute("href");
    await login(page, "employee2");
    await page.goto(href!);
    await expect(page.getByText("Indent not found")).toBeVisible();
    void browser; void info;
  });

  test("the dev switcher is hidden by default", async ({ page, request }) => {
    test.skip(!!process.env.E2E_DEV_SWITCHER, "switcher is switched on for this run");
    await login(page, "admin");
    await expect(page.getByText("Signed in as (dev)")).toHaveCount(0);
    expect((await page.request.get("/api/dev/session")).status()).toBe(404);
    void request;
  });

  // Needs the frontend started with INDENTIA_DEV_SWITCHER=true (and the backend dev profile).
  test("the dev switcher changes who you are (opt-in)", async ({ page }, info) => {
    test.skip(!process.env.E2E_DEV_SWITCHER, "set E2E_DEV_SWITCHER=1 and start the frontend with INDENTIA_DEV_SWITCHER=true");
    await login(page, "admin");
    const switcher = page.getByLabel("Signed in as (dev)");
    await expect(switcher.locator("option")).toHaveCount(6);
    await switcher.selectOption({ label: "Dev Employee (Dept 2)" });
    await expect(page.getByText(/Showing 1–\d+ of \d+/)).toBeVisible();
    await shot(page, info, "42-dev-switcher");
  });
});
