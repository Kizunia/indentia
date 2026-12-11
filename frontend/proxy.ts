import { NextResponse, type NextRequest } from "next/server";
import { devAutoLoginEnabled } from "@/lib/dev-auto-login";

// Dev auto sign-in (plan task 4). A page cannot set cookies, so this runs before the page: when
// INDENTIA_DEV_AUTO_LOGIN=true and there is no session cookie, it signs in as the sample "dev-admin" user through
// the backend's dev session endpoint, so the page already renders as that user. Off in production.
// Next 16 reads process.env at request time here; the flag is false by default.
const COOKIE = "indentia_session";

export async function proxy(request: NextRequest) {
  if (!devAutoLoginEnabled(process.env) || request.cookies.has(COOKIE)) return NextResponse.next();

  const backend = (process.env.BACKEND_URL ?? "http://localhost:8080").replace(/\/+$/, "");
  try {
    const res = await fetch(`${backend}/api/dev/session`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ userId: "dev-admin" }),
      cache: "no-store",
    });
    if (!res.ok) return NextResponse.next(); // not a dev backend: fall through to /login
    const { accessToken, expiresAt } = (await res.json()) as { accessToken: string; expiresAt?: string };
    const seconds = expiresAt ? Math.floor((Date.parse(expiresAt) - Date.now()) / 1000) : 0;

    // Make the cookie visible to this very request (the page about to render), and set it for the browser.
    const headers = new Headers(request.headers);
    headers.set("cookie", [request.headers.get("cookie"), `${COOKIE}=${accessToken}`].filter(Boolean).join("; "));
    const response = NextResponse.next({ request: { headers } });
    response.cookies.set(COOKIE, accessToken, {
      httpOnly: true,
      sameSite: "lax",
      path: "/",
      secure: process.env.SESSION_COOKIE_SECURE === "true",
      ...(seconds > 0 ? { maxAge: seconds } : {}),
    });
    return response;
  } catch {
    return NextResponse.next(); // backend down: the page reports it
  }
}

// Pages only: not the API routes, static files, the login page or the error pages.
export const config = {
  matcher: ["/((?!api|_next/static|_next/image|favicon.ico|login|forbidden).*)"],
};
