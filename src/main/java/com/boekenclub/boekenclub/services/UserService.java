package com.boekenclub.boekenclub.services;

import com.boekenclub.boekenclub.controllers.payload.SignupRequest;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.models.enums.Role;
import com.boekenclub.boekenclub.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User getUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentPrincipalName = authentication.getName();
        return userRepository.findByEmail(currentPrincipalName)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    public boolean userExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public void saveUserBySignupRequest(SignupRequest signupRequest) {
        signupRequest.setRole(Role.USER);
        User user = new User(signupRequest.getFirstname(),
                signupRequest.getLastname(),
                signupRequest.getEmail(),
                passwordEncoder.encode(signupRequest.getPassword()),
                signupRequest.getRole());
        userRepository.save(user);
    }
}
