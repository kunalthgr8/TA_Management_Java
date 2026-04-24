package com.iitbhilai.ta.dto.auth;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String userType,
        String idNumber,
        String name,
        String email
) {}
