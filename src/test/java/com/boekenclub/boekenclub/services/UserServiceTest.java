package com.boekenclub.boekenclub.services;

import com.boekenclub.boekenclub.controllers.payload.SignupRequest;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.enums.Role;
import com.boekenclub.boekenclub.repositories.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final String EMAIL = "jan@example.com";

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(String email) {
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(email, "n/a"));
    }

    @Test
    void getUserReturnsAuthenticatedUser() {
        authenticateAs(EMAIL);
        User user = mock(User.class);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        assertThat(userService.getUser()).isSameAs(user);
    }

    @Test
    void getUserThrowsWhenAuthenticatedUserIsUnknown() {
        authenticateAs(EMAIL);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUser())
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");
    }

    @Test
    void getUserThrowsWithoutAuthentication() {
        assertThatThrownBy(() -> userService.getUser())
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void getUserByEmailReturnsUser() {
        User user = mock(User.class);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        assertThat(userService.getUserByEmail(EMAIL)).isSameAs(user);
    }

    @Test
    void getUserByEmailThrowsWhenUnknown() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserByEmail(EMAIL))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    void userExistsReturnsTrue() {
        when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

        assertThat(userService.userExists(EMAIL)).isTrue();
    }

    @Test
    void userExistsReturnsFalse() {
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);

        assertThat(userService.userExists(EMAIL)).isFalse();
    }

    @Test
    void saveUserBySignupRequestEncodesPasswordAndAssignsUserRole() {
        SignupRequest request = mock(SignupRequest.class);
        when(request.getFirstname()).thenReturn("Jan");
        when(request.getLastname()).thenReturn("Jansen");
        when(request.getEmail()).thenReturn(EMAIL);
        when(request.getPassword()).thenReturn("plain-password");
        when(request.getRole()).thenReturn(Role.USER);
        when(passwordEncoder.encode("plain-password")).thenReturn("encoded-password");

        userService.saveUserBySignupRequest(request);

        verify(request).setRole(Role.USER);
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertThat(saved.getFirstname()).isEqualTo("Jan");
        assertThat(saved.getLastname()).isEqualTo("Jansen");
        assertThat(saved.getEmail()).isEqualTo(EMAIL);
        assertThat(saved.getPassword()).isEqualTo("encoded-password");
        assertThat(saved.getRole()).isEqualTo(Role.USER);
    }
}
