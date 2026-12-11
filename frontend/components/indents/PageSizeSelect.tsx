"use client";

import { useId, useOptimistic, useTransition } from "react";
import { savePageSize } from "@/app/indents/actions";
import { PAGE_SIZES } from "@/lib/shared/page-size";

/** "Rows per page" choice of the indent list. Changing it returns to page 1 with the same filters. */
export default function PageSizeSelect({ value, firstPageHref }: { value: number; firstPageHref: string }) {
  const id = useId();
  const [pending, startTransition] = useTransition();
  const [shown, setShown] = useOptimistic(value);

  const change = (next: number) =>
    startTransition(async () => {
      setShown(next);
      await savePageSize(next, firstPageHref);
    });

  return (
    <div className="flex items-center gap-2 text-[12.5px] text-[var(--ink-soft)]">
      <label htmlFor={id}>Rows per page</label>
      {/* w-auto! because .input is outside the CSS layers and would otherwise keep full width. */}
      <select id={id} className="input w-auto!" value={shown} disabled={pending} onChange={(e) => change(Number(e.target.value))}>
        {PAGE_SIZES.map((size) => (
          <option key={size} value={size}>
            {size}
          </option>
        ))}
      </select>
    </div>
  );
}
