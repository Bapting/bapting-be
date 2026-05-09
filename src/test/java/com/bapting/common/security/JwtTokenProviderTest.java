package com.bapting.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class JwtTokenProviderTest {

    @Test
    void shouldCreateAndValidateAccessToken() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("unit-test-secret-at-least-32-characters");
        properties.setIssuer("bapting-test");
        properties.setAccessTokenExpirationSeconds(3600);
        properties.setRefreshTokenExpirationSeconds(7200);

        JwtTokenProvider provider = new JwtTokenProvider(properties);

        String token = provider.createAccessToken(7L, "user@test.com");

        assertThat(provider.isValid(token)).isTrue();
        assertThat(provider.getUserId(token)).isEqualTo(7L);
        assertThat(provider.getEmail(token)).isEqualTo("user@test.com");
        assertThat(provider.getExpiration(token)).isNotNull();
    }
}
