# 3. Creating an indent

Press **New Indent**. (If you do not see it, your role cannot create indents, see [roles](06-roles.md).)

![New indent form](screenshots/10-new-indent-empty.png)

## 1. Indent information
- **Indent Number** is shown as "Expected IND-…". The final number is confirmed when you save, so it can change if someone else saves first. You are told if it does.
- Choose the **Indent Type** and **Department** (your own department is already chosen).
- **Date**, **Time** and **Created By** are filled in by the system and cannot be edited.
- **Remark** is optional free text.

## 2. Add items
In **Add an item**:
1. Start typing in **Item Name** or **Item Code**. A list appears. Pick one. The other box, the specification, drawing number, unit and **Current Stock** fill in automatically.
2. Enter the **Required Quantity** (up to 3 decimals), check the **Unit**, optionally a **Purpose**, and the **Required Date** (not before the indent date).
3. Press **Add Item**.

![Searching for an item](screenshots/12-item-search.png)

If something is missing or wrong, a message lists the problems and the fields are highlighted.

![Validation message](screenshots/11-add-item-validation.png)

The same item cannot be added twice. Change the quantity of the existing line instead. Each added line appears in **Current item list**, where you can **Edit** (then Done or Cancel) or **Remove** it. Removing needs no confirmation.

## 3. Save
**Save Draft** is available once there is at least one item. **Save & Submit** saves and sends it for approval in one step (only if your role may submit). **Cancel** asks "Discard this indent?" if you have entered items.

![Form with two items](screenshots/13-new-indent-with-items.png)

You are asked to confirm. If stock changed since you added the items, you are told which items changed and can press **Update stock values**. You can still save: the indent records the current stock.

![Confirm save](screenshots/14-confirm-save.png)

Then "Indent saved" shows the final number. Press **View indent** to open it.

![Saved](screenshots/15-indent-saved.png)

On a phone the form is one column:

![New indent on a phone](screenshots/m-10-new-indent.png)
