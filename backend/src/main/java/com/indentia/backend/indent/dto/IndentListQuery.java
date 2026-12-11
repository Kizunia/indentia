package com.indentia.backend.indent.dto;

import java.time.LocalDate;
import java.util.List;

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
 * @param size rows per page, one of {@link #PAGE_SIZES}; the export ignores it, like {@code page}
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
        @Min(value = 1, message = "Page is not valid.") Integer page,
        Integer size) {

    /** The page size when none is asked for. */
    public static final int PAGE_SIZE = 10;

    /** The page sizes a user can choose from. */
    public static final List<Integer> PAGE_SIZES = List.of(PAGE_SIZE, 20, 50);

    public IndentListQuery {
        search = search == null || search.isBlank() ? null : search.trim();
        createdBy = createdBy == null || createdBy.isBlank() ? null : createdBy.trim();
    }

    public int pageOrFirst() {
        return page == null ? 1 : page;
    }

    public int sizeOrDefault() {
        return size == null ? PAGE_SIZE : size;
    }

    /** The same filters for page one, as the export uses them. */
    public static IndentListQuery none() {
        return new IndentListQuery(null, null, null, null, null, null, null, null, 1, null);
    }
}
