package com.trustshield.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private final JwtService jwt = new JwtService("unit-test-only-secret-with-at-least-32-bytes");

    @Test
    void issuedTokenContainsAccountAndRoleAndExpiresInFuture() {
        AppUser user = new AppUser("reviewer@example.test", "not-a-real-password-hash", "OPERATIONS_USER");
        JwtService.IssuedToken issued = jwt.issue(user);
        var claims = jwt.parse(issued.value());
        assertEquals(user.getEmail(), claims.getSubject());
        assertEquals("OPERATIONS_USER", claims.get("role", String.class));
        assertTrue(issued.expiresAt().isAfter(Instant.now()));
    }

    @Test
    void rejectsTamperedToken() {
        String token = jwt.issue(new AppUser("user@example.test", "hash", "OPERATIONS_USER")).value();
        String tampered = token.substring(0, token.length() - 2) + "xx";
        assertThrows(JwtException.class, () -> jwt.parse(tampered));
    }

    @Test
    void rejectsInsufficientSecretLength() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService("too-short"));
    }
}
