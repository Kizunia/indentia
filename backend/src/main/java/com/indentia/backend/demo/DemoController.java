package com.indentia.backend.demo;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Sample role-gated routes showing the authorization pattern.
 * Access rules live in {@code security.SecurityConfig}. Safe to delete once real features exist.
 */
@RestController
@RequestMapping("/api/demo")
class DemoController {

    @GetMapping("/user")
    Map<String, Object> anyUser(Authentication auth) {
        return reply("any authenticated user", auth);
    }

    @GetMapping("/admin")
    Map<String, Object> admin(Authentication auth) {
        return reply("ADMIN", auth);
    }

    @GetMapping("/approver")
    Map<String, Object> approver(Authentication auth) {
        return reply("APPROVER or ADMIN", auth);
    }

    @GetMapping("/store")
    Map<String, Object> store(Authentication auth) {
        return reply("STORE_KEEPER or ADMIN", auth);
    }

    private static Map<String, Object> reply(String requires, Authentication auth) {
        return Map.of(
                "requires",
                requires,
                "user",
                auth.getName(),
                "roles",
                auth.getAuthorities().stream()
                        .map(a -> a.getAuthority())
                        .filter(a -> a != null && a.startsWith("ROLE_"))
                        .toList());
    }
}
