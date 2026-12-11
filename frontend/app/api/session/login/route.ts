import { NextResponse } from "next/server";
import { errorFromResponse } from "@/lib/server/backend";
import { getConfig } from "@/lib/server/config";
import { writeToken } from "@/lib/server/session";

// POST {email, password} -> Spring /api/auth/login -> httpOnly cookie. The token itself is never returned.
export async function POST(request: Request) {
  let body: unknown;
  try {
    body = await request.json();
  } catch {
    return NextResponse.json({ code: "VALIDATION_FAILED", detail: "Please correct the highlighted fields." }, { status: 400 });
  }
  let res: Response;
  try {
    res = await fetch(`${getConfig().backendUrl}/api/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      body: JSON.stringify(body),
      cache: "no-store",
    });
  } catch {
    return NextResponse.json({ code: "INTERNAL", detail: "Something went wrong. Please try again." }, { status: 502 });
  }
  if (!res.ok) {
    const e = await errorFromResponse(res);
    return NextResponse.json(
      { code: e.code, title: "", status: e.status, detail: e.message, fieldErrors: e.fieldErrors, requestId: e.requestId },
      { status: e.status },
    );
  }
  const { accessToken, expiresAt } = (await res.json()) as { accessToken: string; expiresAt?: string };
  await writeToken(accessToken, expiresAt);
  return NextResponse.json({ ok: true });
}
