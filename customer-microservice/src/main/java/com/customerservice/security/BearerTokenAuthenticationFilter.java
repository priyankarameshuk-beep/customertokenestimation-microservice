package com.customerservice.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

@RequiredArgsConstructor
@Slf4j
public class BearerTokenAuthenticationFilter extends OncePerRequestFilter {
    private final BearerTokenValidator tokenValidator;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token = tokenValidator.extractToken(authorizationHeader);

            if (token != null && tokenValidator.isValidToken(token)) {
                BearerTokenAuthentication authentication = new BearerTokenAuthentication(
                    token, "user", Collections.emptyList()
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
                log.debug("Token authenticated successfully");
            } else if (authorizationHeader != null) {
                log.warn("Invalid token provided in Authorization header");
            }
        } catch (Exception e) {
            log.error("Error during token validation: ", e);
        }

        filterChain.doFilter(request, response);
    }
}
