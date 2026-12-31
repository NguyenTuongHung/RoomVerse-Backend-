package com.example.app.features.auth.dto;

import com.example.app.features.auth.entity.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateRoleRequest(
        @NotNull Role role
) {
}
