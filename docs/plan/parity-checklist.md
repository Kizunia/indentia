# Feature parity checklist (Phase 5)

> Part of the [implementation plan](README.md). Source of truth for the prototype is `indent-edi/` (read-only).


Copy this list into the parity audit. "Same as prototype" means the same text, order, state and behaviour.

**Layout and navigation**
- [ ] Skip link "Skip to main content"; `/` redirects to `/indents`; page titles "Indents · Organize Indent System", "New Indent · …", "<number> · …".
- [ ] Navy sidebar "Organize Indent" / "Material request console"; links "All Indents" (view) and "New Indent" (create only), `aria-current` on the active one; a top bar under `md`.
- [ ] Sidebar sticky to the viewport, with the footer (user label "Name · Role Label", dev switcher) pinned bottom-left while scrolling (change 05).
- [ ] Dev switcher "Signed in as (dev)" lists the 6 dev users, switching refreshes the data as that user, "Could not switch user." on failure; hidden outside dev.
- [ ] Standard pages: forbidden ("You do not have permission to do this" / "Ask an administrator if you need access." / "Back to indents"), not found ("Indent not found" …), error ("Something went wrong" + Reference + "Try again"), loading skeleton.

**Indent list**
- [ ] Heading "Indents" and the "New Indent" button only with create permission.
- [ ] Filter bar: "Search Indent Number" (max 30, debounced 300 ms), Indent Type "All types", Department "All departments", Status "All statuses", Created By "Anyone" (creators in scope), "Clear filters" (disabled when nothing is set). State in the URL; back, refresh and shared links keep it; any change resets to page 1.
- [ ] Date picker "Indent Creation Date (Single or Range)": one box, placeholder "Select 1 day or From – To range", range calendar with month/year dropdowns, Monday-first weeks, guidance banner (the three texts of change 08), Done/Clear/Today, Escape and outside click cancel unapplied edits, quick clear; 1 date → `date`, 2 dates → `dateFrom`/`dateTo`; future days visible but disabled; a future value in the URL shows "Indent creation date cannot be in the future." and falls back to the unfiltered list; "to" before "from" shows its message.
- [ ] Table columns: checkbox (with export permission), Details ("Items" expand button with chevron, `aria-expanded`), Indent Number (link), Type, Date, Time (HH:mm), Department, Created By, Status badge (text + colour), Items (count, right-aligned), actions: "Open" (boxed `btn-edit`), "Delete" only when `canDelete`.
- [ ] Vertical grid lines on tables; the expanded row framed with an accent left border and a boxed item grid (change 03); "Loading items…" and the inline error state.
- [ ] Selection: the header checkbox selects the page; the banner "All N indents on this page are selected. Select all T matching"; then "All T matching indents are selected. Clear selection"; the button "Export selected (n)" / "Export all matching filters (T)" / "Exporting…", disabled at 0.
- [ ] Delete from the list: confirm "Delete indent" / "Are you sure you want to delete this Indent (<number>)?" / "Delete"; refreshes; errors in the dialog.
- [ ] Empty state "No indents match your filters." + "Try different filters, or clear them to see every indent." + "New Indent" when allowed.
- [ ] Pagination: "Showing a–b of N" / "No records", boxed Prev/Next (disabled look at the ends), a 5-page window with ellipses, `aria-current` page; 10 per page by default, "Rows per page" 10 / 20 / 50 ([ADR 0020](../technical/adr/0020-selectable-page-size.md)).
- [ ] Scope: Employee sees only their own; Head sees the department (header or any line); Purchase, Store and Admin see all.

**New indent**
- [ ] Redirect to forbidden without create permission. Heading "New Indent"; section "Indent information".
- [ ] Indent Number read-only "Expected <number>" + hint "Final number is confirmed when you save."; Indent Type and Department selects ("Select…"; Department defaults to the user's); Date, Time (HH:mm) and Created By read-only from the server; Remark textarea.
- [ ] "Add an item" panel with **no** new-item mode and **no** radios (change 02).
- [ ] Item Name and Item Code comboboxes: the name list shows names only, the code list shows codes only, sorted by code (change 01); 250 ms debounce; the older request is aborted; "Searching…", "Could not search right now. Try again.", "No matching items.", "More items match. Refine your search."; Arrow, Enter and Escape keys; picking in one fills the other plus Specification, Drawing Number (read-only, placeholder "—"), the default Unit and Current Stock; typing in one clears the other; leaving with an exact unique name or code selects it.
- [ ] Department (defaults to the header), Specification, Drawing Number, Required Quantity, Unit, Purpose, Required Date (`min` = indent date), Current Stock ("—", "Checking…", value + unit, "Not available", "Not available (could not be retrieved)" + error dialog).
- [ ] Stock refreshed on window focus and again just before Add.
- [ ] Add validation: "Select an item." / "Enter a valid Item Code." / "Select an item from the list." / the duplicate message / department, quantity, unit and date messages; the error dialog lists them and the fields are highlighted.
- [ ] Current item list ("Current item list (n)"): 12 columns, "No items yet. Add at least one item to save this indent.", "Edit" (boxed) and "Remove" per row; row edit with Done/Cancel (boxed), red cell borders, inline messages and the dialog (change 04); screen-reader notes "X added." / "X removed."; removal needs no confirmation.
- [ ] Buttons "Save Draft", "Save & Submit" (only with submit permission), "Cancel" (red outline, change 03); disabled with no lines + hint "Add at least one item to save."; header errors open the dialog; zero lines → "An Indent cannot be saved without at least one Item.".
- [ ] Before the confirmation: stock re-read; when changed, "Stock changed since you added these items:" with "X: was A, now B", "You can still save. The saved indent records the current stock." and the button "Update stock values".
- [ ] Confirmations: "Save indent" / "Are you sure you want to save this Indent?" / "Save"; "Save and submit" / "Are you sure you want to save and submit this Indent? It will be sent for approval." / "Save and submit".
- [ ] Success modal "Indent saved" / "Indent submitted", "Indent Number: <n>", "This differs from the number shown earlier because another indent was saved first." when it differs, "View indent" → the detail page.
- [ ] Cancel with items → "Discard this indent?" / "Entered items will be lost." / "Discard"; the browser unload guard while items exist.

**Indent detail**
- [ ] Heading = the number (monospace) + status badge + "View only" pill when it applies; boxed "All indents" back link (change 03).
- [ ] "Indent Details" card with Facts: Indent Type, Department, Date, Time, Created By, Created At, Submitted At (only when submitted), Remark (full width).
- [ ] Toolbar panel: left "Edit"/"Done editing" (`aria-pressed`), "Submit", "Delete"; right "Print", "Export"; each shown only per `permissions`/actions; icons as in the prototype.
- [ ] Draft stock notice (with icon): "Stock changed since this draft was saved:" … "This does not block you. Stock values are refreshed when you submit."
- [ ] Edit mode: Remark editor + "Update remark" (disabled until changed); the item list in edit mode (Remove hidden when only 1 line); "Add Item to indent" form; every change asks "Update indent" / "Are you sure you want to update this Indent?" / "Update"; remove asks "Delete item" / "Are you sure you want to delete this Item?" / "Delete"; cancelling an add keeps the typed values.
- [ ] Submit: stock re-check, "Submit indent" / "Are you sure you want to submit this Indent?" / "Submit", the change list + "Submitting records the current stock."; afterwards read-only, Edit/Delete gone.
- [ ] Delete: "Delete indent" / "Are you sure you want to delete this Indent?" → back to the list.
- [ ] Items heading with a count pill; read-only item grid with all 10 SRS 8.2 columns.
- [ ] Version conflict (edit in two tabs): the dialog "Indent was changed" + "Reload".
- [ ] Print: landscape, controls hidden, print header (system name, number, "Printed on <date time> by <user>"), all lines, the header repeated per page.
- [ ] Export one: downloads `indents-YYYYMMDD-HHmm.xlsx` with that indent's lines.

**Server rules (spot-check through the API)**
- [ ] Forged `status`, `createdBy`, `indentNumber`, stock or unknown fields → 400.
- [ ] Every write on a Submitted indent → 409 NOT_EDITABLE; a stale version → 409 VERSION_CONFLICT.
- [ ] Purchase/Store cannot create, edit, submit or delete (403); an Employee cannot see another user's indent (404).
- [ ] Creating an indent does not change `stock_master`.

---

