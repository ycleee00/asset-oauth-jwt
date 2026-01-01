package com.hello.asset.domain.auth.model.vo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("RefreshToken Value Object 테스트")
class RefreshTokenTest {

    private static final String VALID_JWT = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
    private static final String VALID_TOKEN_WITH_BEARER = "Bearer " + VALID_JWT;

    @Test
    @DisplayName("유효한 토큰으로 RefreshToken을 생성할 수 있다")
    void from_shouldCreateRefreshToken() {
        // when
        RefreshToken token = RefreshToken.from(VALID_TOKEN_WITH_BEARER);

        // then
        assertThat(token).isNotNull();
        assertThat(token.getValue()).isEqualTo(VALID_TOKEN_WITH_BEARER);
        assertThat(token.getActualToken()).isEqualTo(VALID_JWT);
    }

    @Test
    @DisplayName("Bearer 접두사 없이 순수 JWT로 RefreshToken을 생성할 수 있다")
    void fromRaw_shouldCreateRefreshTokenWithBearerPrefix() {
        // when
        RefreshToken token = RefreshToken.fromRaw(VALID_JWT);

        // then
        assertThat(token).isNotNull();
        assertThat(token.getValue()).isEqualTo(VALID_TOKEN_WITH_BEARER);
        assertThat(token.getActualToken()).isEqualTo(VALID_JWT);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "  ", "\t", "\n"})
    @DisplayName("null이거나 공백인 토큰으로 from을 호출하면 예외가 발생한다")
    void from_shouldThrowExceptionWhenValueIsNullOrBlank(String invalidToken) {
        // when & then
        assertThatThrownBy(() -> RefreshToken.from(invalidToken))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Token value cannot be null or empty");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "  ", "\t", "\n"})
    @DisplayName("null이거나 공백인 토큰으로 fromRaw를 호출하면 예외가 발생한다")
    void fromRaw_shouldThrowExceptionWhenValueIsNullOrBlank(String invalidToken) {
        // when & then
        assertThatThrownBy(() -> RefreshToken.fromRaw(invalidToken))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("JWT token cannot be null or empty");
    }

    @Test
    @DisplayName("Bearer 접두사가 없는 토큰으로 from을 호출하면 예외가 발생한다")
    void from_shouldThrowExceptionWhenBearerPrefixIsMissing() {
        // when & then
        assertThatThrownBy(() -> RefreshToken.from(VALID_JWT))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Token must start with 'Bearer ' prefix");
    }

    @Test
    @DisplayName("Bearer 접두사만 있고 실제 토큰이 없으면 예외가 발생한다")
    void from_shouldThrowExceptionWhenOnlyBearerPrefix() {
        // when & then
        assertThatThrownBy(() -> RefreshToken.from("Bearer "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Token value after 'Bearer ' prefix cannot be empty");
    }

    @Test
    @DisplayName("동일한 토큰 값을 가진 RefreshToken은 동등하다")
    void equals_shouldReturnTrueForSameValue() {
        // given
        RefreshToken token1 = RefreshToken.from(VALID_TOKEN_WITH_BEARER);
        RefreshToken token2 = RefreshToken.from(VALID_TOKEN_WITH_BEARER);

        // when & then
        assertThat(token1).isEqualTo(token2);
        assertThat(token1.hashCode()).isEqualTo(token2.hashCode());
    }

    @Test
    @DisplayName("다른 토큰 값을 가진 RefreshToken은 동등하지 않다")
    void equals_shouldReturnFalseForDifferentValue() {
        // given
        RefreshToken token1 = RefreshToken.from(VALID_TOKEN_WITH_BEARER);
        RefreshToken token2 = RefreshToken.from("Bearer differentToken123");

        // when & then
        assertThat(token1).isNotEqualTo(token2);
    }

    @Test
    @DisplayName("AccessToken과 RefreshToken은 같은 값이어도 동등하지 않다")
    void equals_shouldReturnFalseForDifferentTokenType() {
        // given
        RefreshToken refreshToken = RefreshToken.from(VALID_TOKEN_WITH_BEARER);
        AccessToken accessToken = AccessToken.from(VALID_TOKEN_WITH_BEARER);

        // when & then
        assertThat(refreshToken).isNotEqualTo(accessToken);
    }

    @Test
    @DisplayName("toString은 마스킹된 토큰 문자열을 반환한다")
    void toString_shouldReturnMaskedToken() {
        // given
        RefreshToken token = RefreshToken.from(VALID_TOKEN_WITH_BEARER);

        // when
        String result = token.toString();

        // then
        assertThat(result).contains("RefreshToken");
        assertThat(result).doesNotContain(VALID_JWT);
    }

    @Test
    @DisplayName("짧은 토큰의 toString은 완전히 마스킹된다")
    void toString_shouldReturnFullyMaskedForShortToken() {
        // given
        RefreshToken token = RefreshToken.from("Bearer short");

        // when
        String result = token.toString();

        // then
        assertThat(result).contains("RefreshToken");
        assertThat(result).contains("***masked***");
    }
}