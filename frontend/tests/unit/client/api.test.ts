import { afterEach, describe, expect, it, vi } from "vitest";
import { ApiError, apiDownload, apiFetch, isAborted, toApiError } from "@/lib/client/api";

const json = (body: unknown, status: number, headers: Record<string, string> = {}) =>
  new Response(JSON.stringify(body), { status, headers: { "Content-Type": "application/json", ...headers } });

afterEach(() => vi.unstubAllGlobals());

async function failure(res: Response): Promise<ApiError> {
  vi.stubGlobal("fetch", vi.fn().mockResolvedValue(res));
  return apiFetch("/api/x").then(
    () => {
      throw new Error("expected a failure");
    },
    (e) => e as ApiError,
  );
}

describe("ProblemDetail parsing (docs/plan/contracts/errors.md)", () => {
  it("reads code, detail, fieldErrors and requestId", async () => {
    const e = await failure(
      json(
        { type: "about:blank", title: "Please check the form", status: 400, detail: "Please correct the highlighted fields.", code: "VALIDATION_FAILED", fieldErrors: { "items.0.requiredQuantity": "Enter a quantity." }, requestId: "r-1" },
        400,
      ),
    );
    expect(e).toBeInstanceOf(ApiError);
    expect(e.code).toBe("VALIDATION_FAILED");
    expect(e.message).toBe("Please correct the highlighted fields.");
    expect(e.status).toBe(400);
    expect(e.fieldErrors).toEqual({ "items.0.requiredQuantity": "Enter a quantity." });
    expect(e.requestId).toBe("r-1");
  });

  it("still accepts the prototype's {error:{...}} envelope", async () => {
    const e = await failure(json({ error: { code: "NOT_EDITABLE", message: "Not a Draft.", requestId: "r-2" } }, 409));
    expect(e.code).toBe("NOT_EDITABLE");
    expect(e.message).toBe("Not a Draft.");
    expect(e.requestId).toBe("r-2");
  });

  it("never shows raw text: a non-JSON or unknown body becomes the generic message", async () => {
    const e = await failure(new Response("<html>boom</html>", { status: 500 }));
    expect(e.code).toBe("INTERNAL");
    expect(e.message).toBe("Something went wrong. Please try again.");
    expect((await failure(json({ unexpected: true }, 500))).code).toBe("INTERNAL");
  });
});

describe("network and abort handling", () => {
  it("reports an unreachable server as NETWORK", async () => {
    vi.stubGlobal("fetch", vi.fn().mockRejectedValue(new TypeError("failed")));
    await expect(apiFetch("/api/x")).rejects.toMatchObject({ code: "NETWORK" });
  });

  it("reports an aborted request as ABORTED", async () => {
    vi.stubGlobal("fetch", vi.fn().mockRejectedValue(new DOMException("x", "AbortError")));
    const e = await apiFetch("/api/x").catch((x) => x);
    expect(isAborted(e)).toBe(true);
    expect(toApiError(new Error("raw")).code).toBe("INTERNAL");
  });

  it("returns undefined for 204 and the parsed body otherwise", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(new Response(null, { status: 204 })));
    expect(await apiFetch("/api/x", { method: "DELETE" })).toBeUndefined();
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(json({ a: 1 }, 200)));
    expect(await apiFetch("/api/x")).toEqual({ a: 1 });
  });
});

describe("export download", () => {
  it("returns the blob and the file name from Content-Disposition", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue(new Response("xlsx", { status: 200, headers: { "Content-Disposition": 'attachment; filename="indents-20261209-1530.xlsx"' } })),
    );
    const { blob, filename } = await apiDownload("/api/indents/export", { method: "POST", json: {} });
    expect(filename).toBe("indents-20261209-1530.xlsx");
    expect(blob.size).toBe(4);
  });

  it("maps a ProblemDetail failure to its code, and a broken stream to EXPORT_FAILED", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(json({ code: "EXPORT_FAILED", detail: "The export could not be completed. Please try again." }, 500)));
    await expect(apiDownload("/x", { method: "POST", json: {} })).rejects.toMatchObject({ code: "EXPORT_FAILED" });
    vi.stubGlobal("fetch", vi.fn().mockRejectedValue(new TypeError("reset")));
    await expect(apiDownload("/x", { method: "POST", json: {} })).rejects.toMatchObject({ code: "EXPORT_FAILED" });
  });
});
