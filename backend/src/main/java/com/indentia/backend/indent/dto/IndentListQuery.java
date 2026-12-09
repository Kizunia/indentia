package com.indentia.backend.indent.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import com.indentia.backend.indent.enums.IndentStatus;

/**
 * Filters of the indent list and of the filtered export. They combine with AND. {@code date} is one day;
 * {@code dateFrom} and {@code dateTo} are inclusive.
 *
 * @param search partial, case-insensitive match on the indent number (an exact match is listed first)
 * @param createdBy the creator's email
 */
public record IndentListQuery(
        @Size(max = 30, message = "Search is too long.") String search,
        @Positive(message = "Indent type is not valid.") Long indentTypeId,
        @Positive(message = "Department is not valid.") Long departmentId,
        IndentStatus status,

        @Size(max = 255, message = "Created by is too long.")
        String createdBy,

        LocalDate date,
        LocalDate dateFrom,
        LocalDate dateTo,
        @Min(value = 1, message = "Page is not valid.") Integer page) {

    public static final int PAGE_SIZE = 10;

    public IndentListQuery {
        search = search == null || search.isBlank() ? null : search.trim();
        createdBy = createdBy == null || createdBy.isBlank() ? null : createdBy.trim();
    }

    public int pageOrFirst() {
        return page == null ? 1 : page;
    }

    /** The same filters for page one, as the export uses them. */
    public static IndentListQuery none() {
        return new IndentListQuery(null, null, null, null, null, null, null, null, 1);
    }
}
