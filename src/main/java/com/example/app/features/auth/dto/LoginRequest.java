package com.example.app.features.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LoginRequest(
        @NotBlank(message = "Email không được để trống")
        @Pattern(
                regexp = "^[A-Za-z0-9._%+-]+@gmail\\.com$",
                flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "Vui lòng đăng nhập bằng địa chỉ email @gmail.com"
        )
        String email,

        @NotBlank(message = "Mật khẩu không được để trống")
        String password
) {
}
