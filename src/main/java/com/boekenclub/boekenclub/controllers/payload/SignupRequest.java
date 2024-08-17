package com.boekenclub.boekenclub.controllers.payload;

import com.boekenclub.boekenclub.models.enums.Role;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignupRequest {

    @NotBlank
    private String firstname;
    @NotBlank
    private String lastname;
    @NotBlank
    @Email
    private String email;
    @NotBlank
    private String password;

    // Only for pilot to prevent others from accessing it
    @NotBlank
    private String secret;

    @Enumerated(EnumType.STRING)
    private Role role;
}
