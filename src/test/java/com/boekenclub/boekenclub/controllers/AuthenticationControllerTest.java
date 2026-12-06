package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.config.JwtService;
import com.boekenclub.boekenclub.services.UserService;
import org.junit.jupiter.api.AfterEach;
import com.boekenclub.boekenclub.config.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthenticationController.class)
@ContextConfiguration(classes = {AuthenticationController.class, SecurityConfiguration.class, TestSecurityBeans.class})
@WithAnonymousUser
class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String SIGNIN_BODY = """
            {"email": "jan@example.com", "password": "Password123!"}
            """;

    @MockitoBean
    private AuthenticationManager authenticationManager;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserService userService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private static String signupBody(String secret) {
        return """
                {"firstname": "Jan", "lastname": "Jansen", "email": "jan@example.com",
                 "password": "Password123!", "secret": "%s"}
                """.formatted(secret);
    }

    @Test
    void signinReturnsUsernameAndJwt() throws Exception {
        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("jan@example.com");
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userService.userExists("jan@example.com")).thenReturn(true);
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(jwtService.generateJwt(userDetails)).thenReturn("test-jwt");

        mockMvc.perform(post("/api/v1/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON).content(SIGNIN_BODY))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("jan@example.com")))
                .andExpect(content().string(containsString("test-jwt")));

        verify(authenticationManager).authenticate(
                new UsernamePasswordAuthenticationToken("jan@example.com", "Password123!"));
    }

    @Test
    void signinRejectsUnknownEmail() throws Exception {
        when(userService.userExists("jan@example.com")).thenReturn(false);

        mockMvc.perform(post("/api/v1/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON).content(SIGNIN_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Error: Email is incorrect")));

        verifyNoInteractions(authenticationManager, jwtService);
    }

    @Test
    void signinWithWrongPasswordIsRejectedWithForbidden() throws Exception {
        when(userService.userExists("jan@example.com")).thenReturn(true);
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/api/v1/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON).content(SIGNIN_BODY))
                .andExpect(status().isForbidden());

        verifyNoInteractions(jwtService);
    }

    @Test
    void signupRegistersNewUser() throws Exception {
        when(userService.userExists("jan@example.com")).thenReturn(false);

        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON).content(signupBody("2+2=5")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("User registered succesfully")));

        verify(userService).saveUserBySignupRequest(any());
    }

    @Test
    void signupRejectsWrongSecret() throws Exception {
        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON).content(signupBody("2+2=4")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string(containsString("Error: secret is wrong")));

        verifyNoInteractions(userService);
    }

    @Test
    void signupRejectsEmailAlreadyInUse() throws Exception {
        when(userService.userExists("jan@example.com")).thenReturn(true);

        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON).content(signupBody("2+2=5")))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Error: Email is already in use!")));

        verify(userService, never()).saveUserBySignupRequest(any());
    }
}
