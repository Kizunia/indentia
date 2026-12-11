import { redirect } from "next/navigation";
import { backendFetch, guarded } from "@/lib/server/backend";
import { can, requireSession } from "@/lib/server/current-user";
import type { Meta } from "@/lib/types";
import NewIndentForm from "@/components/indents/NewIndentForm";

export const metadata = { title: "New Indent · Organize Indent System" };

interface ExpectedNumber {
  expectedNumber: string;
  indentDate: string;
  indentTime: string;
}

// UC-01 (DEC-017): server shell. Masters, the user, the server clock and the
// expected number are loaded here; the form is a client island.
export default async function NewIndentPage() {
  const session = await requireSession();
  if (!can(session, "indent.create")) redirect("/forbidden");
  const [meta, next] = await guarded(() =>
    Promise.all([backendFetch<Meta>("/api/meta"), backendFetch<ExpectedNumber>("/api/indents/next-number")])
  );

  return (
    <NewIndentForm
      meta={meta}
      expectedNumber={next.expectedNumber}
      indentDate={next.indentDate}
      indentTime={next.indentTime}
      createdBy={session.user.name}
      defaultDepartmentId={session.user.departmentId ?? null}
      canSubmit={can(session, "indent.submit")}
      allowDuplicates={meta.settings.allowDuplicateItems}
    />
  );
}
