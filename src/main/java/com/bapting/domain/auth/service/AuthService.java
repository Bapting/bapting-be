package com.bapting.domain.auth.service;

import com.bapting.common.error.ApiException;
import com.bapting.common.error.ErrorCode;
import com.bapting.common.security.JwtTokenProvider;
import com.bapting.domain.auth.dto.AuthTokenResponse;
import com.bapting.domain.auth.dto.LoginRequest;
import com.bapting.domain.auth.dto.LogoutRequest;
import com.bapting.domain.auth.dto.SignupRequest;
import com.bapting.domain.auth.dto.TokenRefreshRequest;
import com.bapting.domain.auth.entity.RefreshToken;
import com.bapting.domain.auth.repository.RefreshTokenRepository;
import com.bapting.domain.user.entity.User;
import com.bapting.domain.user.entity.UserRole;
import com.bapting.domain.user.repository.UserRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final Clock clock;

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            Clock clock
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.clock = clock;
    }

    @Transactional
    public AuthTokenResponse signup(SignupRequest request) {
        if (userRepository.existsByStudentId(request.studentId())) {
            throw new ApiException(ErrorCode.CONFLICT, "Student ID is already in use.");
        }

        User user = new User(
                request.studentId(),
                passwordEncoder.encode(request.password()),
                UserRole.USER
        );
        userRepository.save(user);
        return issueTokens(user);
    }

    @Transactional
    public AuthTokenResponse login(LoginRequest request) {
        User user = userRepository.findByStudentId(request.studentId())
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED, "Invalid student ID or password."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Invalid student ID or password.");
        }

        return issueTokens(user);
    }

    @Transactional
    public AuthTokenResponse refresh(TokenRefreshRequest request) {
        if (!jwtTokenProvider.isValid(request.refreshToken())) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Invalid refresh token.");
        }

        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED, "Refresh token was not found."));

        if (refreshToken.isRevoked() || refreshToken.isExpired(now())) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Refresh token is expired.");
        }

        return issueTokens(refreshToken.getUser());
    }

    @Transactional
    public void logout(LogoutRequest request) {
        refreshTokenRepository.findByToken(request.refreshToken())
                .ifPresent(token -> {
                    token.revoke();
                    refreshTokenRepository.save(token);
                });
    }

    private AuthTokenResponse issueTokens(User user) {
        refreshTokenRepository.deleteAllByUser_Id(user.getId());

        String accessToken = jwtTokenProvider.createAccessToken(user.getId(), user.getStudentId());
        String refreshTokenValue = jwtTokenProvider.createRefreshToken(user.getId());

        LocalDateTime refreshExpiresAt = LocalDateTime.ofInstant(
                jwtTokenProvider.getExpiration(refreshTokenValue),
                ZoneId.systemDefault()
        );
        refreshTokenRepository.save(new RefreshToken(user, refreshTokenValue, refreshExpiresAt));

        return new AuthTokenResponse(
                accessToken,
                jwtTokenProvider.getExpiration(accessToken).getEpochSecond(),
                refreshTokenValue,
                user.getId(),
                user.getStudentId(),
                user.getNickname()
        );
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
