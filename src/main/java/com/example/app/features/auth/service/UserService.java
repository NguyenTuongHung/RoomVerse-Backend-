package com.example.app.features.auth.service;

import com.example.app.common.exception.AppException;
import com.example.app.features.auth.dto.UpdateProfileRequest;
import com.example.app.features.auth.dto.UpdateRoleRequest;
import com.example.app.features.auth.dto.UserResponse;
import com.example.app.features.auth.entity.User;
import com.example.app.features.auth.repository.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserResponse getMe(Long currentUserId) {
        return UserResponse.from(findById(currentUserId));
    }

    @Transactional
    public UserResponse updateMe(Long currentUserId, UpdateProfileRequest request) {
        User user = findById(currentUserId);
        user.setFullName(request.fullName().trim());
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse updateUserRole(Long currentAdminId, Long targetUserId, UpdateRoleRequest request) {
        if (currentAdminId.equals(targetUserId)) {
            throw new AppException(HttpStatus.CONFLICT, "CANNOT_CHANGE_OWN_ROLE", "Không thể tự thay đổi quyền của chính mình");
        }
        User target = findById(targetUserId);
        target.setRole(request.role());
        return UserResponse.from(userRepository.save(target));
    }

    private User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "Không tìm thấy người dùng"));
    }
}
