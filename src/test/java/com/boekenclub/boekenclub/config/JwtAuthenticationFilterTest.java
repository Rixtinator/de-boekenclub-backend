package com.boekenclub.boekenclub.config;

import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.enums.Role;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private FilterChain chain;
    @Mock
    private JwtService jwtService;
    @Mock
    private UserDetailsService userDetailsService;
    @Mock
    private PrintWriter printWriter;
    @Mock
    private SecurityContext securityContext;

    private JwtAuthenticationFilter jwtAuthenticationFilter;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtAuthenticationFilter = new JwtAuthenticationFilter(jwtService, userDetailsService);
        userDetails = new User("firstname", "lastname", "email", "password", Role.USER);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void doFilterInternal_withAuthPath() throws ServletException, IOException {
        // prepare
        when(request.getServletPath()).thenReturn("/api/v1/auth");

        // execute
        jwtAuthenticationFilter.doFilterInternal(request, response, chain);

        // verify
        verify(chain).doFilter(request, response);
        verifyNoInteractions(jwtService);
        verifyNoInteractions(userDetailsService);
    }

    @Test
    void doFilterInternal_withValidToken() throws ServletException, IOException {
        // prepare
        when(request.getServletPath()).thenReturn("api/v1/else");
        when(request.getHeader("Authorization")).thenReturn("Bearer token");
        when(jwtService.validateJwtToken("token")).thenReturn(true);
        when(jwtService.extractUsername("token")).thenReturn("email");
        when(userDetailsService.loadUserByUsername("email")).thenReturn(userDetails);

        // execute
        jwtAuthenticationFilter.doFilterInternal(request, response, chain);

        // verify
        verify(chain).doFilter(request, response);

        ArgumentCaptor<Authentication> captor = ArgumentCaptor.forClass(Authentication.class);
        verify(securityContext).setAuthentication(captor.capture());
        Authentication authentication = captor.getValue();
        assertNotNull(authentication);
    }

    @Test
    void doFilterInternal_withInvalidToken() throws ServletException, IOException {
        // prepare
        StringWriter stringWriter = new StringWriter();
        printWriter = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(printWriter);

        when(request.getServletPath()).thenReturn("api/v1/else");
        when(request.getHeader("Authorization")).thenReturn("Bearer token");
        when(jwtService.validateJwtToken("token")).thenReturn(false);

        // execute
        jwtAuthenticationFilter.doFilterInternal(request, response, chain);

        // verify
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        verify(response).setContentType("application/json");
        assertThat(stringWriter.toString()).contains("Unauthorized: Invalid or missing token");
    }
}