import { cookies } from "next/headers";
import Link from "next/link";
import { redirect } from "next/navigation";
import { backendFetch, guarded } from "@/lib/server/backend";
import { can, requireSession } from "@/lib/server/current-user";
import { PAGE_SIZE_COOKIE, parsePageSize } from "@/lib/shared/page-size";
import { listQuerySchema } from "@/lib/shared/schemas/indent";
import type { IndentPage, Meta } from "@/lib/types";
import FilterBar, { type FilterValues } from "@/components/indents/FilterBar";
import IndentListTable from "@/components/indents/IndentListTable";
import PageSizeSelect from "@/components/indents/PageSizeSelect";
import Pagination from "@/components/ui/Pagination";

export const metadata = { title: "Indents · Organize Indent System" };

type SearchParams = Promise<Record<string, string | string[] | undefined>>;

const FILTER_KEYS = ["search", "indentTypeId", "departmentId", "status", "createdBy", "date", "dateFrom", "dateTo"] as const;

// FR-11..FR-15 (DEC-017): rendered on the server; filters and page live in the
// URL so refresh, back and shared links keep the same view. The page size is a
// per-browser preference in a cookie, not part of the URL (ADR 0020).
export default async function IndentsPage({ searchParams }: { searchParams: SearchParams }) {
  const session = await requireSession();
  const raw = await searchParams;
  const flat: Record<string, string> = {};
  for (const [k, v] of Object.entries(raw)) {
    const value = Array.isArray(v) ? v[0] : v;
    if (value !== undefined) flat[k] = value;
  }

  // The business date comes from the backend (meta.settings.today), not from this server's clock.
  const meta = await guarded(() => backendFetch<Meta>("/api/meta"));
  const today = meta.settings.today;

  // Invalid filters (e.g. "to" before "from" or a future creation date) fall back to the unfiltered list with a message.
  const parsed = listQuerySchema.safeParse(flat);
  const futureDate =
    parsed.success &&
    Boolean(
      (parsed.data.date && parsed.data.date > today) ||
        (parsed.data.dateFrom && parsed.data.dateFrom > today) ||
        (parsed.data.dateTo && parsed.data.dateTo > today)
    );
  const validFilters = parsed.success && !futureDate;
  const filterError = !parsed.success
    ? parsed.error.issues[0]?.message ?? "Some filters are not valid."
    : futureDate
      ? "Indent creation date cannot be in the future."
      : undefined;
  const query = validFilters ? parsed.data : { page: 1 };

  const params = new URLSearchParams();
  for (const k of FILTER_KEYS) if (query[k as keyof typeof query] !== undefined) params.set(k, String(query[k as keyof typeof query]));
  if (query.page && query.page > 1) params.set("page", String(query.page));
  params.set("size", String(parsePageSize((await cookies()).get(PAGE_SIZE_COOKIE)?.value)));
  const [result, { creators }] = await guarded(() =>
    Promise.all([
      backendFetch<IndentPage>(`/api/indents?${params.toString()}`),
      backendFetch<{ creators: { id: string; name: string }[] }>("/api/indents/creators"),
    ])
  );

  const initial = Object.fromEntries(FILTER_KEYS.map((k) => [k, validFilters ? String(query[k] ?? "") : ""])) as unknown as FilterValues;
  const exportFilters = Object.fromEntries(
    FILTER_KEYS.flatMap((k) => (validFilters && query[k] !== undefined ? [[k, query[k] as string | number]] : []))
  );

  const hrefFor = (page: number) => {
    const params = new URLSearchParams();
    for (const k of FILTER_KEYS) if (initial[k]) params.set(k, initial[k]);
    if (page > 1) params.set("page", String(page));
    const qs = params.toString();
    return qs ? `/indents?${qs}` : "/indents";
  };

  // A page past the end (an old link, or Back after choosing a larger size) goes to the last page.
  if (result.items.length === 0 && result.total > 0 && result.page > 1) {
    redirect(hrefFor(Math.ceil(result.total / result.pageSize)));
  }

  return (
    <div className="mx-auto max-w-[1400px] space-y-4 p-4 sm:p-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-xl font-bold">Indents</h1>
        {can(session, "indent.create") && (
          <Link href="/indents/new" className="btn btn-primary no-print">
            New Indent
          </Link>
        )}
      </div>

      <FilterBar meta={meta} creators={creators} initial={initial} maxDate={today} error={filterError} />

      {/* The key clears selected and expanded rows when the page size changes. */}
      <IndentListTable
        key={result.pageSize}
        items={result.items}
        total={result.total}
        filters={exportFilters}
        canExport={can(session, "indent.export")}
        canCreate={can(session, "indent.create")}
      />
      <Pagination page={result.page} pageSize={result.pageSize} total={result.total} hrefFor={hrefFor}>
        <PageSizeSelect value={result.pageSize} firstPageHref={hrefFor(1)} />
      </Pagination>
    </div>
  );
}
