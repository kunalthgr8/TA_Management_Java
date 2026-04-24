package com.iitbhilai.ta.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank String idNumber,
        @NotBlank String userType,
        @NotBlank String oldPassword,
        @NotBlank @Size(min = 6) String newPassword
) {}
