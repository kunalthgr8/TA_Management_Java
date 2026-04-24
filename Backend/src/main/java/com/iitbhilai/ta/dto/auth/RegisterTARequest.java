package com.iitbhilai.ta.dto.auth;

import jakarta.validation.constraints.*;

public record RegisterTARequest(
        @NotBlank(message = "ID number is required")
        String idNumber,

        @NotBlank(message = "Name is required")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        String password,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number")
        String phoneNumber,

        String gender,
        String bio
) {}
