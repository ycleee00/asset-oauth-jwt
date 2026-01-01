package com.hello.asset.domain.auth.model.vo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

@DisplayName("AccessToken Value Object 테스트")
class AccessTokenTest {

    private static final String VALID_JWT = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
    private static final String VALID_TOKEN_WITH_BEARER = "Bearer " + VALID_JWT;

    @Test
    @DisplayName("유효한 토큰으로 AccessToken을 생성할 수 있다")
    void from_shouldCreateAccessToken() {
        // when
        AccessToken token = AccessToken.from(VALID_TOKEN_WITH_BEARER);

        // then
        assertThat(token).isNotNull();
        assertThat(token.getValue()).isEqualTo(VALID_TOKEN_WITH_BEARER);
        assertThat(token.getActualToken()).isEqualTo(VALID_JWT);
    }

    @Test
    @DisplayName("Bearer 접두사 없이 순수 JWT로 AccessToken을 생성할 수 있다")
    void fromRaw_shouldCreateAccessTokenWithBearerPrefix() {
        // when
        AccessToken token = AccessToken.fromRaw(VALID_JWT);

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
        assertThatThrownBy(() -> AccessToken.from(invalidToken))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Token value cannot be null or empty");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "  ", "\t", "\n"})
    @DisplayName("null이거나 공백인 토큰으로 fromRaw를 호출하면 예외가 발생한다")
    void fromRaw_shouldThrowExceptionWhenValueIsNullOrBlank(String invalidToken) {
        // when & then
        assertThatThrownBy(() -> AccessToken.fromRaw(invalidToken))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("JWT token cannot be null or empty");
    }

    @Test
    @DisplayName("Bearer 접두사가 없는 토큰으로 from을 호출하면 예외가 발생한다")
    void from_shouldThrowExceptionWhenBearerPrefixIsMissing() {
        // when & then
        assertThatThrownBy(() -> AccessToken.from(VALID_JWT))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Token must start with 'Bearer ' prefix");
    }

    @Test
    @DisplayName("Bearer 접두사만 있고 실제 토큰이 없으면 예외가 발생한다")
    void from_shouldThrowExceptionWhenOnlyBearerPrefix() {
        // when & then
        assertThatThrownBy(() -> AccessToken.from("Bearer "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Token value after 'Bearer ' prefix cannot be empty");
    }

    @Test
    @DisplayName("동일한 토큰 값을 가진 AccessToken은 동등하다")
    void equals_shouldReturnTrueForSameValue() {
        // given
        AccessToken token1 = AccessToken.from(VALID_TOKEN_WITH_BEARER);
        AccessToken token2 = AccessToken.from(VALID_TOKEN_WITH_BEARER);

        // when & then
        assertThat(token1).isEqualTo(token2);
        assertThat(token1.hashCode()).isEqualTo(token2.hashCode());
    }

    @Test
    @DisplayName("다른 토큰 값을 가진 AccessToken은 동등하지 않다")
    void equals_shouldReturnFalseForDifferentValue() {
        // given
        AccessToken token1 = AccessToken.from(VALID_TOKEN_WITH_BEARER);
        AccessToken token2 = AccessToken.from("Bearer differentToken123");

        // when & then
        assertThat(token1).isNotEqualTo(token2);
    }

    @Test
    @DisplayName("toString은 마스킹된 토큰 문자열을 반환한다")
    void toString_shouldReturnMaskedToken() {
        // given
        AccessToken token = AccessToken.from(VALID_TOKEN_WITH_BEARER);

        // when
        String result = token.toString();

        // then
        assertThat(result).contains("AccessToken");
        assertThat(result).doesNotContain(VALID_JWT);
    }

    @Test
    @DisplayName("짧은 토큰의 toString은 완전히 마스킹된다")
    void toString_shouldReturnFullyMaskedForShortToken() {
        // given
        AccessToken token = AccessToken.from("Bearer short");

        // when
        String result = token.toString();

        // then
        assertThat(result).contains("AccessToken");
        assertThat(result).contains("***masked***");
    }
}