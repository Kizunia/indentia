package com.indentia.backend.user.seed;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.indentia.backend.user.Role;
import com.indentia.backend.user.User;
import com.indentia.backend.user.UserRepository;

/**
 * Creates one demo user per role on startup when {@code app.seed.enabled=true}.
 * Idempotent: existing emails are skipped. Active only in the dev and test profiles.
 */
@Component
@Profile({"dev", "test"}) // never in prod, even if app.seed.enabled is set
@ConditionalOnBooleanProperty("app.seed.enabled")
public class DemoUserSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoUserSeeder.class);

    static final List<DemoUser> DEMO_USERS = List.of(
            new DemoUser("admin@ex.com", "Admin@1234", "Demo Admin", Role.ADMIN),
            new DemoUser("user1@ex.com", "User1@1234", "Demo User", Role.USER),
            new DemoUser("approver@ex.com", "Approver@1234", "Demo Approver", Role.APPROVER),
            new DemoUser("store@ex.com", "Store@1234", "Demo Store Keeper", Role.STORE_KEEPER));

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoUserSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int created = 0;
        for (DemoUser demo : DEMO_USERS) {
            if (userRepository.existsByEmailIgnoreCase(demo.email())) {
                continue;
            }
            userRepository.save(
                    new User(demo.email(), passwordEncoder.encode(demo.password()), demo.fullName(), demo.role()));
            created++;
        }
        log.info("Demo user seeding complete: {} created, {} already present", created, DEMO_USERS.size() - created);
    }

    record DemoUser(String email, String password, String fullName, Role role) {}
}
