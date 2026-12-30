package com.example.app.features.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ForgotPasswordRequest(
        @NotBlank(message = "Email không được để trống")
        @Pattern(
                regexp = "^[A-Za-z0-9._%+-]+@gmail\\.com$",
                flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "Vui lòng sử dụng địa chỉ email có đuôi @gmail.com"
        )
        String email
) {
}
