package com.indentia.backend.user;

import java.util.Optional;

/**
 * What the {@code user} feature needs to know about departments, without depending on the {@code indent}
 * feature that owns them (coupling rule 3, no package cycles). The {@code indent} feature implements it.
 */
public interface DepartmentDirectory {

    /** The id of the department with this code, e.g. {@code PRODUCTION}, if it exists. */
    Optional<Long> findIdByCode(String departmentCode);
}
