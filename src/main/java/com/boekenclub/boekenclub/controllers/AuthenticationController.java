package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.controllers.payload.LoginRequest;
import com.boekenclub.boekenclub.controllers.payload.MessageResponse;
import com.boekenclub.boekenclub.controllers.payload.SignupRequest;
import com.boekenclub.boekenclub.controllers.payload.UserInfoResponse;
import com.boekenclub.boekenclub.config.JwtService;
import com.boekenclub.boekenclub.models.enums.Role;
import com.boekenclub.boekenclub.models.User;
import com.boekenclub.boekenclub.repositories.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@CrossOrigin (origins = {"http://localhost:4200", "https://de-boekenkast-angular.vercel.app"}, maxAge = 3600, allowCredentials = "true")
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    JwtService jwtService;

    @Autowired
    UserRepository userRepository;

    @Autowired
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/signin")
    public ResponseEntity<?> signin(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("Received request to sign in");
        if (!userRepository.existsByEmail(loginRequest.getEmail())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is incorrect"));
        }
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        ResponseCookie jwtCookie = jwtService.generateJwtCookie(userDetails);
        log.debug("JWT cookies send with request: " + jwtCookie);

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                .body(new UserInfoResponse(userDetails.getUsername()));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest signupRequest) {
        log.info("Received request to sign up");
        if (!secretIsRight(signupRequest.getSecret())) {
            return ResponseEntity.unprocessableEntity().body(new MessageResponse("Error: secret is wrong"));
        }
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
        }

        signupRequest.setRole(Role.USER);
        User user = new User(signupRequest.getFirstname(),
                signupRequest.getLastname(),
                signupRequest.getEmail(),
                passwordEncoder.encode(signupRequest.getPassword()),
                signupRequest.getRole());
        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse("User registered succesfully"));
    }

    private boolean secretIsRight(String secret) {
        String secretSentence = "2+2=5";
        if (Objects.equals(secret, secretSentence)) {
            return true;
        }
        return false;
    }

    @PostMapping("/signout")
    public ResponseEntity<?> signout() {
        log.info("Received request to sign out");
        ResponseCookie cookie = jwtService.getCleanCookie();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new MessageResponse("You've been signed out!"));
    }
}
