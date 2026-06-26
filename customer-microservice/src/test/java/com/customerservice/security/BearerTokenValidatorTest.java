package com.customerservice.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Bearer Token Validator Tests")
class BearerTokenValidatorTest {
    @InjectMocks
    private BearerTokenValidator tokenValidator;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(tokenValidator, "validToken", "secret-token-key");
    }

    @Test
    @DisplayName("Should validate correct token")
    void testValidToken() {
        boolean isValid = tokenValidator.isValidToken("secret-token-key");
        assertTrue(isValid);
    }

    @Test
    @DisplayName("Should reject invalid token")
    void testInvalidToken() {
        boolean isValid = tokenValidator.isValidToken("invalid-token");
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Should reject null token")
    void testNullToken() {
        boolean isValid = tokenValidator.isValidToken(null);
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Should reject empty token")
    void testEmptyToken() {
        boolean isValid = tokenValidator.isValidToken("");
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Should extract token from Bearer header")
    void testExtractToken() {
        String authHeader = "Bearer secret-token-key";
        String token = tokenValidator.extractToken(authHeader);
        assertEquals("secret-token-key", token);
    }

    @Test
    @DisplayName("Should return null for invalid Bearer header")
    void testExtractTokenInvalidFormat() {
        String token = tokenValidator.extractToken("Basic xyz");
        assertNull(token);
    }

    @Test
    @DisplayName("Should return null for null header")
    void testExtractTokenNullHeader() {
        String token = tokenValidator.extractToken(null);
        assertNull(token);
    }
}
