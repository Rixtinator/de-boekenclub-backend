package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.config.JwtAuthenticationFilter;
import com.boekenclub.boekenclub.config.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.io.IOException;

import static org.mockito.Mockito.mock;

/**
 * Beans that SecurityConfiguration needs. The JWT filter is replaced by a pass-through,
 * so the authentication from @WithMockUser is kept and the real authorization rules still run.
 */
@TestConfiguration
class TestSecurityBeans {

    @Bean
    JwtAuthenticationFilter jwtAuthFilter() {
        return new JwtAuthenticationFilter(mock(JwtService.class), mock(UserDetailsService.class)) {
            @Override
            protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                            @NonNull FilterChain filterChain) throws IOException, ServletException {
                filterChain.doFilter(request, response);
            }
        };
    }

    @Bean
    AuthenticationProvider authenticationProvider() {
        return mock(AuthenticationProvider.class);
    }
}
