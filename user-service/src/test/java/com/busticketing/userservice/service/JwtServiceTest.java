package com.busticketing.userservice.service;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService();

    @Test
    void should_generate_token_with_email_and_user_id_and_extract_them_correctly() {
        String email = "test.user@example.com";
        UUID userId = UUID.randomUUID();

        ReflectionTestUtils.setField(
                jwtService,
                "jwtSecret",
                "NGQ2MzUxNjY1NDY4NTc2ZDVhNzEzNDc0MzczNzIxN2EyNTQzMmE0NjJkNGE2MTZlNjQ1MjY3NTU2YjU4NmUzMg=="
        );
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L);

        String token = jwtService.generateToken(email, userId);

        assertNotNull(token);
        assertEquals(email, jwtService.extractEmail(token));
        assertEquals(userId, jwtService.extractUserId(token));
        assertTrue(jwtService.isTokenValid(token, email));
    }
}
