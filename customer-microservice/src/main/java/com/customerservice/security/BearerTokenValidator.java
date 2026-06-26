package com.customerservice.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class BearerTokenValidator {
    @Value("${app.security.bearer-token:secret-token-key}")
    private String validToken;

    public boolean isValidToken(String token) {
        if (token == null || token.isEmpty()) {
            log.warn("Token is null or empty");
            return false;
        }

        // For production, implement JWT validation or OAuth2 token validation
        // For this demo, we do simple string comparison
        boolean isValid = token.equals(validToken);
        if (!isValid) {
            log.warn("Invalid token provided");
        }
        return isValid;
    }

    public String extractToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }
        return null;
    }
}
