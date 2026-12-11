import { NextResponse, type NextRequest } from "next/server";
import { getConfig } from "@/lib/server/config";
import { PASS_THROUGH_RESPONSE_HEADERS } from "@/lib/server/proxy-headers";
import { readToken } from "@/lib/server/session";

// BFF proxy (R7): the browser calls same-origin /api/...; this adds the Bearer from the httpOnly cookie and forwards
// to Spring. The browser's cookies are never forwarded, and only the listed response headers come back.
// Only the data routes are proxied: login and the dev session have their own handlers that manage the cookie.
const ALLOWED = new Set(["indents", "items", "stock", "meta", "me"]);

type Ctx = { params: Promise<{ path: string[] }> };

async function forward(request: NextRequest, { params }: Ctx): Promise<Response> {
  const { path } = await params;
  if (!ALLOWED.has(path[0])) return NextResponse.json({ code: "NOT_FOUND", detail: "We could not find what you were looking for." }, { status: 404 });

  const headers = new Headers({ Accept: request.headers.get("accept") ?? "application/json" });
  const contentType = request.headers.get("content-type");
  if (contentType) headers.set("Content-Type", contentType);
  const token = await readToken();
  if (token) headers.set("Authorization", `Bearer ${token}`);

  const hasBody = request.method !== "GET" && request.method !== "HEAD";
  let upstream: Response;
  try {
    upstream = await fetch(`${getConfig().backendUrl}/api/${path.map(encodeURIComponent).join("/")}${request.nextUrl.search}`, {
      method: request.method,
      headers,
      body: hasBody ? await request.arrayBuffer() : undefined,
      cache: "no-store",
    });
  } catch {
    return NextResponse.json({ code: "INTERNAL", detail: "Something went wrong. Please try again." }, { status: 502 });
  }

  const out = new Headers();
  for (const name of PASS_THROUGH_RESPONSE_HEADERS) {
    const value = upstream.headers.get(name);
    if (value) out.set(name, value);
  }
  // Streams the body (the .xlsx export) without buffering it.
  return new Response(upstream.status === 204 ? null : upstream.body, { status: upstream.status, headers: out });
}

export const GET = forward;
export const POST = forward;
export const PATCH = forward;
export const DELETE = forward;
