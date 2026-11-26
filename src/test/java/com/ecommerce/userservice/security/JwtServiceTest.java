package com.ecommerce.userservice.security;

import com.ecommerce.userservice.model.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    // A valid Base64-encoded 256-bit (32-byte) key for tests
    private static final String TEST_SECRET = "dGhpcy1pcy1hLTI1Ni1iaXQtc2VjcmV0LWtleS1mb3ItaHMyNTYtc2lnbmluZw==";
    private static final long EXPIRATION_MS = 3_600_000L; // 1 hour

    private JwtService jwtService;
    private User user;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(TEST_SECRET, EXPIRATION_MS);

        user = new User("Alice", "alice@example.com", "9876543210", "encodedPwd", "User");
        user.setId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
    }

    @Test
    void generateToken_producesTokenWithExpectedClaims() {
        String token = jwtService.generateToken(user);

        Claims claims = jwtService.extractClaims(token);

        assertThat(claims.getSubject()).isEqualTo(user.getId().toString());
        assertThat(claims.get("email", String.class)).isEqualTo(user.getEmail());
        assertThat(claims.get("role", String.class)).isEqualTo(user.getRole());
    }

    @Test
    void isTokenValid_returnsFalse_forExpiredToken() {
        // Generate a token that expires immediately (0 ms expiration)
        JwtService shortLivedJwt = new JwtService(TEST_SECRET, 0L);
        String token = shortLivedJwt.generateToken(user);

        // Give the token a moment to expire
        try { Thread.sleep(10); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }

        assertThat(shortLivedJwt.isTokenValid(token)).isFalse();
    }

    @Test
    void extractClaims_throwsException_forTamperedToken() {
        String token = jwtService.generateToken(user);
        String tampered = token.substring(0, token.length() - 5) + "XXXXX";

        assertThatThrownBy(() -> jwtService.extractClaims(tampered))
                .isInstanceOf(Exception.class);
    }
}
