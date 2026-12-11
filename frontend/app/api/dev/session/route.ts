import { NextResponse } from "next/server";
import { errorFromResponse } from "@/lib/server/backend";
import { getConfig } from "@/lib/server/config";
import { devSwitcherEnabled } from "@/lib/dev-auto-login";
import { readToken, writeToken } from "@/lib/server/session";

// Dev switcher (R6): lists the sample users and signs in as one without a password. The backend only has this
// endpoint in the dev and test profiles; elsewhere it answers 404 and so does this route (the switcher then hides).
const url = () => `${getConfig().backendUrl}/api/dev/session`;
const unreachable = () => NextResponse.json({ code: "INTERNAL", detail: "Something went wrong. Please try again." }, { status: 502 });

const hidden = () => NextResponse.json({ code: "NOT_FOUND", detail: "Not found." }, { status: 404 });

export async function GET() {
  if (!devSwitcherEnabled(process.env)) return hidden();
  const token = await readToken();
  let res: Response;
  try {
    res = await fetch(url(), { headers: token ? { Authorization: `Bearer ${token}` } : {}, cache: "no-store" });
  } catch {
    return unreachable();
  }
  if (!res.ok) {
    const e = await errorFromResponse(res);
    return NextResponse.json({ code: e.code, detail: e.message }, { status: e.status });
  }
  return NextResponse.json(await res.json());
}

export async function POST(request: Request) {
  if (!devSwitcherEnabled(process.env)) return hidden();
  let body: unknown;
  try {
    body = await request.json();
  } catch {
    return NextResponse.json({ code: "VALIDATION_FAILED", detail: "Please correct the highlighted fields." }, { status: 400 });
  }
  let res: Response;
  try {
    res = await fetch(url(), { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body), cache: "no-store" });
  } catch {
    return unreachable();
  }
  if (!res.ok) {
    const e = await errorFromResponse(res);
    return NextResponse.json({ code: e.code, detail: e.message, fieldErrors: e.fieldErrors }, { status: e.status });
  }
  const { accessToken, expiresAt } = (await res.json()) as { accessToken: string; expiresAt?: string };
  await writeToken(accessToken, expiresAt);
  return NextResponse.json({ ok: true });
}
