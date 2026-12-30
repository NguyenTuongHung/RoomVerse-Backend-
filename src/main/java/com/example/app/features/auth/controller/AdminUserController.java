package com.example.app.features.auth.controller;

import com.example.app.common.response.ApiResponse;
import com.example.app.features.auth.dto.UpdateRoleRequest;
import com.example.app.features.auth.dto.UserResponse;
import com.example.app.features.auth.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<UserResponse>> listUsers() {
        return ApiResponse.ok(userService.listAllUsers());
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserResponse> updateRole(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequest request
    ) {
        Long adminId = (Long) authentication.getPrincipal();
        return ApiResponse.ok(userService.updateUserRole(adminId, id, request));
    }
}
