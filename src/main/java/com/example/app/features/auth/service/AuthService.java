package com.example.app.features.auth.service;

import com.example.app.common.exception.AppException;
import com.example.app.features.auth.dto.AuthResponse;
import com.example.app.features.auth.dto.ForgotPasswordRequest;
import com.example.app.features.auth.dto.LoginRequest;
import com.example.app.features.auth.dto.RegisterRequest;
import com.example.app.features.auth.dto.ResetPasswordRequest;
import com.example.app.features.auth.dto.UserResponse;
import com.example.app.features.auth.entity.Role;
import com.example.app.features.auth.entity.User;
import com.example.app.features.auth.repository.UserRepository;
import com.example.app.features.auth.security.JwtService;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final long OTP_TTL_SECONDS = 600; // 10 phut
    private final SecureRandom random = new SecureRandom();
    private final Map<String, OtpEntry> otpStore = new ConcurrentHashMap<>();

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new AppException(HttpStatus.CONFLICT, "EMAIL_ALREADY_EXISTS", "Email Gmail này đã được sử dụng");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.CUSTOMER);

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved);
        return new AuthResponse(token, UserResponse.from(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Email hoặc mật khẩu không đúng"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Email hoặc mật khẩu không đúng");
        }

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, UserResponse.from(user));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (!userRepository.existsByEmail(normalizedEmail)) {
            throw new AppException(HttpStatus.NOT_FOUND, "EMAIL_NOT_FOUND", "Không tìm thấy tài khoản với Gmail này");
        }
        String otp = String.format("%06d", random.nextInt(1_000_000));
        otpStore.put(normalizedEmail, new OtpEntry(otp, Instant.now().plusSeconds(OTP_TTL_SECONDS)));

        return Map.of(
                "message", "Đã gửi mã OTP 6 số (hiệu lực 10 phút).",
                "devOtp", otp,
                "expiresInSeconds", OTP_TTL_SECONDS
        );
    }

    @Transactional
    public Map<String, Object> resetPassword(ResetPasswordRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        OtpEntry entry = otpStore.get(normalizedEmail);
        if (entry == null || Instant.now().isAfter(entry.expiresAt()) || !entry.otp().equals(request.otp())) {
            throw new AppException(HttpStatus.BAD_REQUEST, "INVALID_OTP", "Mã OTP không đúng hoặc đã hết hạn");
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "EMAIL_NOT_FOUND", "Không tìm thấy tài khoản"));
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        otpStore.remove(normalizedEmail);

        return Map.of("message", "Đặt lại mật khẩu thành công. Bạn có thể đăng nhập lại.");
    }

    private record OtpEntry(String otp, Instant expiresAt) {
    }
}
