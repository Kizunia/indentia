package com.indentia.backend.indent.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Creates a Draft, or a Draft that is submitted in the same transaction when {@code submit} is true.
 * The number, date, time, creator and status are set by the server, never sent.
 *
 * @param items at least one; an empty list is reported as {@code INDENT_EMPTY}
 */
public record CreateIndentRequest(
        @NotNull(message = "Select a valid indent type.") @Positive(message = "Select a valid indent type.")
        Long indentTypeId,

        @NotNull(message = LineRules.DEPARTMENT) @Positive(message = LineRules.DEPARTMENT)
        Long departmentId,

        @Size(max = LineRules.TEXT_MAX, message = "Remark is too long.")
        String remark,

        Boolean submit,
        @Valid List<@NotNull(message = "Select a valid item.") CreateLineRequest> items) {

    public boolean submitRequested() {
        return Boolean.TRUE.equals(submit);
    }
}
