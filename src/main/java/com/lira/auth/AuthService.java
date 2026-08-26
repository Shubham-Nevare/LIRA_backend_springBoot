package com.lira.auth;

import com.lira.auth.dto.AuthResponse;
import com.lira.auth.dto.LoginRequest;
import com.lira.auth.dto.RegisterRequest;
import com.lira.common.exception.ApiException;
import com.lira.common.security.JwtService;
import com.lira.user.AppUser;
import com.lira.user.UserMapper;
import com.lira.user.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.Base64;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    public AuthService(UserRepository userRepository,
                        RefreshTokenRepository refreshTokenRepository,
                        PasswordEncoder passwordEncoder,
                        JwtService jwtService,
                        UserMapper userMapper) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        AppUser user = userRepository.findByEmployeeIdOrEmailIgnoreCase(request.employeeId().trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw ApiException.badRequest("Passwords do not match");
        }
        if (userRepository.existsByEmployeeId(request.employeeId())) {
            throw ApiException.conflict("Employee ID already registered");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw ApiException.conflict("Email already registered");
        }

        AppUser user = new AppUser();
        user.setEmployeeId(request.employeeId());
        user.setName(request.name());
        user.setEmail(request.email());
        user.setRole(request.role());
        user.setDepartment("Management");
        user.setStatus("Active");
        user.setPerformance(0.0);
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        AppUser saved = userRepository.save(user);
        return issueTokens(saved);
    }

    @Transactional
    public AuthResponse refresh(String refreshToken) {
        if (!jwtService.isValid(refreshToken) || !"refresh".equals(jwtService.extractTokenType(refreshToken))) {
            throw ApiException.unauthorized("Invalid or expired refresh token");
        }

        String hash = hash(refreshToken);
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> ApiException.unauthorized("Refresh token not recognized"));

        if (stored.getRevokedAt() != null || stored.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw ApiException.unauthorized("Refresh token has been revoked or expired");
        }

        // Rotate: revoke old token, issue a new pair
        stored.setRevokedAt(OffsetDateTime.now());
        refreshTokenRepository.save(stored);

        AppUser user = stored.getUser();
        return issueTokens(user);
    }

    private AuthResponse issueTokens(AppUser user) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmployeeId());
        String refreshTokenValue = jwtService.generateRefreshToken(user.getId());

        RefreshToken stored = new RefreshToken();
        stored.setUser(user);
        stored.setTokenHash(hash(refreshTokenValue));
        stored.setExpiresAt(OffsetDateTime.now().plusNanos(jwtService.getRefreshTokenValidityMillis() * 1_000_000));
        refreshTokenRepository.save(stored);

        return new AuthResponse(accessToken, refreshTokenValue, userMapper.toDto(user));
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(digest.digest(value.getBytes()));
        } catch (Exception e) {
            throw new IllegalStateException("Unable to hash token", e);
        }
    }
}
