package com.bapting.domain.auth.dto;

public record AuthTokenResponse(
        String accessToken,
        long accessTokenExpiresAtEpochSeconds,
        String refreshToken,
        Long userId,
        String studentId,
        String nickname
) {
}
