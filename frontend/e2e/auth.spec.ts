import { expect, test } from "@playwright/test";
import { login, shot, USERS } from "./helpers";

test.describe("sign in and out", () => {
  test("a visitor is sent to the login page", async ({ page }, info) => {
    await page.context().clearCookies();
    await page.goto("/indents");
    await expect(page).toHaveURL(/\/login/);
    await expect(page.getByText("Please sign in and try again.")).toBeVisible();
    await page.goto("/login");
    await expect(page.getByText("Use your work email and password.")).toBeVisible();
    await shot(page, info, "01-login");
  });

  test("a wrong password shows a readable message", async ({ page }, info) => {
    await page.context().clearCookies();
    await page.goto("/login");
    await page.getByLabel("Email").fill(USERS.employee1.email);
    await page.getByLabel("Password").fill("wrong-password");
    await page.getByRole("button", { name: /sign in/i }).click();
    await expect(page.getByText("Email or password is incorrect.")).toBeVisible();
    await shot(page, info, "02-login-error");
  });

  test("sign in lands on the indent list, sign out returns to login", async ({ page }) => {
    await login(page, "employee1");
    await expect(page).toHaveTitle("Indents · Organize Indent System");
    await page.getByRole("button", { name: "Sign out" }).click();
    await expect(page).toHaveURL(/\/login/);
    await page.goto("/indents");
    await expect(page).toHaveURL(/\/login/);
  });

  test("the session cookie is httpOnly and no token is readable by scripts", async ({ page, context }) => {
    await login(page, "employee1");
    const cookie = (await context.cookies()).find((c) => c.name === "indentia_session");
    expect(cookie?.httpOnly).toBe(true);
    expect(cookie?.sameSite).toBe("Lax");
    const visible = await page.evaluate(() => document.cookie + JSON.stringify({ ...localStorage }) + JSON.stringify({ ...sessionStorage }));
    expect(visible).not.toMatch(/eyJ/);
  });
});
