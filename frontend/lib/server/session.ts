import "server-only";
import { cookies } from "next/headers";
import { getConfig } from "./config";

// The JWT lives only in this httpOnly cookie. The browser never reads it and Spring never sees the browser's cookies.
export const SESSION_COOKIE = "indentia_session";

/** The access token, or undefined when nobody is signed in. cookies() is async in Next 16. */
export async function readToken(): Promise<string | undefined> {
  return (await cookies()).get(SESSION_COOKIE)?.value;
}

/** Cookie attributes for a token that expires at `expiresAt` (ISO instant from the backend). */
export function cookieOptions(expiresAt: string | undefined) {
  const seconds = expiresAt ? Math.floor((Date.parse(expiresAt) - Date.now()) / 1000) : NaN;
  return {
    httpOnly: true,
    sameSite: "lax" as const,
    path: "/",
    secure: getConfig().cookieSecure,
    ...(Number.isFinite(seconds) && seconds > 0 ? { maxAge: seconds } : {}),
  };
}

/** Stores the token. Only call from a route handler or server action (a page cannot set cookies). */
export async function writeToken(token: string, expiresAt?: string): Promise<void> {
  (await cookies()).set(SESSION_COOKIE, token, cookieOptions(expiresAt));
}

export async function clearToken(): Promise<void> {
  (await cookies()).delete(SESSION_COOKIE);
}
