package com.example.app.features.auth.dto;

public record AuthResponse(
        String accessToken,
        UserResponse user
) {
}
