package com.indentia.backend.user.seed;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.user.DepartmentDirectory;
import com.indentia.backend.user.User;
import com.indentia.backend.user.UserRepository;

/**
 * Creates the {@link DemoUsers} on startup when {@code app.seed.enabled=true}.
 * Idempotent: existing emails are skipped. Active only in the dev and test profiles.
 *
 * <p>Runs after the departments exist ({@link #ORDER}, see {@code ReferenceDataSeeder}) because a user
 * points at a department, and before the sample indents, which are created by these users.
 */
@Component
@Profile({"dev", "test"}) // never in prod, even if app.seed.enabled is set
@ConditionalOnBooleanProperty("app.seed.enabled")
@Order(DemoUserSeeder.ORDER)
public class DemoUserSeeder implements ApplicationRunner {

    /** Seeder order: reference data (10) -> users (20) -> sample indents (30). */
    public static final int ORDER = 20;

    private static final Logger log = LoggerFactory.getLogger(DemoUserSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final DepartmentDirectory departments;

    public DemoUserSeeder(
            UserRepository userRepository, PasswordEncoder passwordEncoder, DepartmentDirectory departments) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.departments = departments;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int created = 0;
        for (DemoUser demo : DemoUsers.ALL) {
            if (userRepository.existsByEmailIgnoreCase(demo.email())) {
                continue;
            }
            userRepository.save(new User(
                    demo.email(),
                    passwordEncoder.encode(demo.password()),
                    demo.fullName(),
                    demo.role(),
                    departmentIdOf(demo)));
            created++;
        }
        log.info("Demo user seeding complete: {} created, {} already present", created, DemoUsers.ALL.size() - created);
    }

    private Long departmentIdOf(DemoUser demo) {
        if (demo.departmentCode() == null) {
            return null;
        }
        return departments
                .findIdByCode(demo.departmentCode())
                .orElseThrow(() -> new IllegalStateException("Department " + demo.departmentCode()
                        + " does not exist yet: the reference data seeder " + "must run before the demo user seeder"));
    }
}
