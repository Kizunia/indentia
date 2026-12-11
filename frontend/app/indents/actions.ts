"use server";

import { cookies } from "next/headers";
import { redirect, RedirectType } from "next/navigation";
import { getConfig } from "@/lib/server/config";
import { PAGE_SIZE_COOKIE, parsePageSize, safeListHref } from "@/lib/shared/page-size";

const ONE_YEAR = 60 * 60 * 24 * 365;

/**
 * Remembers the rows-per-page choice and shows the list again. A server-set cookie is used because some browsers
 * expire cookies written by page script after a few days. Both arguments come from the client, so both are checked.
 */
export async function savePageSize(size: number, returnTo: string): Promise<void> {
  (await cookies()).set(PAGE_SIZE_COOKIE, String(parsePageSize(size)), {
    path: "/",
    maxAge: ONE_YEAR,
    sameSite: "lax",
    httpOnly: true,
    secure: getConfig().cookieSecure,
  });
  redirect(safeListHref(returnTo), RedirectType.replace);
}
