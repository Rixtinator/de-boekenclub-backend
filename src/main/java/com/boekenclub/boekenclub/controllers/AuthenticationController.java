package com.boekenclub.boekenclub.controllers;

import com.boekenclub.boekenclub.config.JwtService;
import com.boekenclub.boekenclub.controllers.payload.LoginRequest;
import com.boekenclub.boekenclub.controllers.payload.MessageResponse;
import com.boekenclub.boekenclub.controllers.payload.SignupRequest;
import com.boekenclub.boekenclub.controllers.payload.UserInfoResponse;
import com.boekenclub.boekenclub.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin (origins = {"http://localhost:4200", "https://de-boekenkast-angular.vercel.app"}, maxAge = 3600, allowCredentials = "true")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;

    @PostMapping("/signin")
    public ResponseEntity<?> signin(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("Received request to sign in");
        if (Boolean.FALSE.equals(userService.userExists(loginRequest.getEmail()))) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is incorrect"));
        }
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String jwt = jwtService.generateJwt(userDetails);
        log.info("JWT send with request: " + jwt);

        return ResponseEntity.ok().body(new UserInfoResponse(userDetails.getUsername(), jwt));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest signupRequest) {
        log.info("Received request to sign up");
        if (!secretIsRight(signupRequest.getSecret())) {
            return ResponseEntity.unprocessableEntity().body(new MessageResponse("Error: secret is wrong"));
        }
        if (Boolean.TRUE.equals(userService.userExists(signupRequest.getEmail()))) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
        }
        userService.saveUserBySignupRequest(signupRequest);
        return ResponseEntity.ok(new MessageResponse("User registered succesfully"));
    }

    private boolean secretIsRight(String secret) {
        String secretSentence = "2+2=5";
        return Objects.equals(secret, secretSentence);
    }
}
