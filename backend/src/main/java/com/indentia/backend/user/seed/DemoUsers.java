package com.indentia.backend.user.seed;

import java.util.List;
import java.util.Optional;

import com.indentia.backend.user.Role;

/**
 * The six SAMPLE users of the prototype's dev session (docs/plan/phases/phase-1-foundation.md, task 6).
 * One catalogue feeds the seeder, the dev session endpoints and the sample indents' creators, so they cannot
 * drift apart. Department codes are those of the sample departments.
 */
public final class DemoUsers {

    /** Signed in by default when no dev user was chosen (the prototype's default). */
    public static final String DEFAULT_ID = "dev-admin";

    // SAMPLE: nothing below is company data.
    public static final List<DemoUser> ALL = List.of(
            new DemoUser(
                    "dev-emp-1",
                    "Dev Employee (Dept 1)",
                    "amit.patil@ex.com",
                    "Amit Patil",
                    Role.DEPARTMENT_EMPLOYEE,
                    "PRODUCTION",
                    "Emp1@1234"),
            new DemoUser(
                    "dev-emp-2",
                    "Dev Employee (Dept 2)",
                    "neha.kulkarni@ex.com",
                    "Neha Kulkarni",
                    Role.DEPARTMENT_EMPLOYEE,
                    "MAINTENANCE",
                    "Emp2@1234"),
            new DemoUser(
                    "dev-head-1",
                    "Dev Department Head (Dept 1)",
                    "sneha.joshi@ex.com",
                    "Sneha Joshi",
                    Role.DEPARTMENT_HEAD,
                    "PRODUCTION",
                    "Head1@1234"),
            new DemoUser(
                    "dev-purchase",
                    "Dev Purchase Employee",
                    "soham.kale@ex.com",
                    "Soham Kale",
                    Role.PURCHASE_EMPLOYEE,
                    null,
                    "Purchase@1234"),
            new DemoUser(
                    "dev-store",
                    "Dev Store Employee",
                    "vikram.rane@ex.com",
                    "Vikram Rane",
                    Role.STORE_EMPLOYEE,
                    null,
                    "Store@1234"),
            new DemoUser(
                    DEFAULT_ID,
                    "Dev Admin",
                    "rohit.deshmukh@ex.com",
                    "Rohit Deshmukh",
                    Role.ADMIN,
                    null,
                    "Admin@1234"));

    private DemoUsers() {}

    public static Optional<DemoUser> findById(String id) {
        return ALL.stream().filter(user -> user.id().equals(id)).findFirst();
    }

    public static Optional<DemoUser> findByEmail(String email) {
        return ALL.stream().filter(user -> user.email().equalsIgnoreCase(email)).findFirst();
    }

    /** The user with this full name, e.g. a sample indent's creator. Fails fast: a typo is a seed-data bug. */
    public static DemoUser requireByFullName(String fullName) {
        return ALL.stream()
                .filter(user -> user.fullName().equals(fullName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No demo user named " + fullName));
    }
}
