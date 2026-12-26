package com.sodak.platform.module.auth.service;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.exception.BusinessException;
import com.sodak.platform.domain.entity.RefreshToken;
import com.sodak.platform.domain.entity.Role;
import com.sodak.platform.domain.entity.User;
import com.sodak.platform.domain.repository.RefreshTokenRepository;
import com.sodak.platform.domain.repository.RoleRepository;
import com.sodak.platform.domain.repository.UserRepository;
import com.sodak.platform.module.auth.dto.AuthResponse;
import com.sodak.platform.module.auth.dto.LoginRequest;
import com.sodak.platform.module.auth.dto.RegisterRequest;
import com.sodak.platform.security.JwtTokenProvider;
import com.sodak.platform.security.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public ApiResponse<AuthResponse> register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail().toLowerCase())) {
            throw new BusinessException("EMAIL_EXISTS", "Email already registered");
        }

        Role candidateRole = roleRepository.findByRoleName(Role.RoleName.CANDIDATE)
                .orElseThrow(() -> new BusinessException("ROLE_NOT_FOUND", "Candidate role not found"));

        User user = User.builder()
                .email(request.getEmail().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .accountStatus(User.AccountStatus.PENDING)
                .roles(Set.of(candidateRole))
                .build();

        user = userRepository.save(user);
        log.info("Registered new user: {} (pending approval)", user.getEmail());

        return ApiResponse.success(null, "Registration successful. Account pending approval.");
    }

    @Transactional
    public ApiResponse<AuthResponse> login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().toLowerCase(),
                        request.getPassword()
                )
        );

        JwtUserDetails userDetails = (JwtUserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found"));

        if (!user.isActive()) {
            throw new BusinessException("ACCOUNT_DISABLED", "Account is disabled or pending approval");
        }

        String accessToken = jwtTokenProvider.generateAccessToken(authentication);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail(), user.getUserId());

        saveRefreshToken(user, refreshToken);

        AuthResponse response = AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getAccessTokenExpiryMinutes() * 60L)
                .build();

        return ApiResponse.success(response, "Login successful");
    }

    @Transactional
    public ApiResponse<AuthResponse> refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BusinessException("INVALID_TOKEN", "Invalid or expired refresh token");
        }

        String tokenHash = hashToken(refreshToken);
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BusinessException("TOKEN_NOT_FOUND", "Refresh token not found"));

        if (!storedToken.isActive()) {
            throw new BusinessException("TOKEN_REVOKED", "Refresh token has been revoked");
        }

        User user = storedToken.getUser();
        if (!user.isActive()) {
            throw new BusinessException("ACCOUNT_DISABLED", "Account is disabled");
        }

        // Rotate refresh token
        refreshTokenRepository.revokeByTokenHash(tokenHash, Instant.now());

        JwtUserDetails userDetails = new JwtUserDetails(
                user.getUserId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRoles().stream()
                        .map(r -> (org.springframework.security.core.GrantedAuthority) () -> "ROLE_" + r.getRoleName())
                        .collect(java.util.stream.Collectors.toSet()),
                true, true, true, true
        );

        org.springframework.security.authentication.UsernamePasswordAuthenticationToken authentication =
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        userDetails, "", userDetails.getAuthorities());

        String newAccessToken = jwtTokenProvider.generateAccessToken(authentication);

        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail(), user.getUserId());
        saveRefreshToken(user, newRefreshToken);

        AuthResponse response = AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getAccessTokenExpiryMinutes() * 60L)
                .build();

        return ApiResponse.success(response, "Token refreshed");
    }

    @Transactional
    public ApiResponse<Void> logout(String refreshToken) {
        if (refreshToken != null) {
            String tokenHash = hashToken(refreshToken);
            refreshTokenRepository.revokeByTokenHash(tokenHash, Instant.now());
        }
        return ApiResponse.success(null, "Logged out successfully");
    }

    private void saveRefreshToken(User user, String refreshToken) {
        String tokenHash = hashToken(refreshToken);
        Instant expiresAt = Instant.now().plusSeconds(jwtTokenProvider.getRefreshTokenExpiryDays() * 24L * 60 * 60);

        RefreshToken token = RefreshToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .expiresAt(expiresAt)
                .build();

        refreshTokenRepository.save(token);
    }

    private String hashToken(String token) {
        try {
            return java.util.Base64.getEncoder().encodeToString(
                    java.security.MessageDigest.getInstance("SHA-256").digest(token.getBytes())
            );
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    // Helper to create UserDetails from User entity
    private JwtUserDetails createUserDetails(User user) {
        return new JwtUserDetails(
                user.getUserId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRoles().stream()
                        .map(r -> (org.springframework.security.core.GrantedAuthority) () -> "ROLE_" + r.getRoleName())
                        .collect(java.util.stream.Collectors.toSet()),
                user.isActive(),
                true, true, true
        );
    }
}