package com.indentia.backend.user.seed;

import com.indentia.backend.user.Role;

/**
 * A SAMPLE user for development and tests, never company data (DEC-003 of the prototype).
 *
 * @param id             the prototype's dev user id, used by the dev session switcher (e.g. {@code dev-emp-1})
 * @param label          text of the "Signed in as (dev)" switcher
 * @param email          sign-in email, lower case; also what an indent stores as {@code created_by}
 * @param fullName       shown as "Created By"
 * @param role           one of the five prototype roles
 * @param departmentCode code of the user's department, or {@code null} for none
 * @param password       sign-in password (sample only)
 */
public record DemoUser(
        String id, String label, String email, String fullName, Role role, String departmentCode, String password) {}
