package com.indentia.backend.indent.access;

import java.util.Set;

/**
 * What the access policy needs to know about an existing indent, and nothing more.
 *
 * @param createdBy     the creator's email (what {@code indent_master.created_by} stores)
 * @param departmentIds the header department plus the department of every line: the "department" scope
 *                      matches when any of them is the user's
 */
public record AuthorizableIndent(String createdBy, Set<Long> departmentIds) {

    public AuthorizableIndent {
        departmentIds = Set.copyOf(departmentIds);
    }
}
