package com.hello.asset.infrastructure.security.jwt.provider;

import com.hello.asset.domain.auth.model.vo.AccessToken;
import com.hello.asset.domain.auth.model.vo.RefreshToken;
import com.hello.asset.infrastructure.security.jwt.dto.JwtDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JwtProvider 단위 테스트")
class JwtProviderTest {

    private JwtProvider jwtProvider;
    private JwtDto jwtDto;

    private static final String TEST_SECRET = "test-secret-key-for-jwt-token-generation-must-be-long-enough";
    private static final String TEST_ENO = "abc123def456";
    private static final List<String> TEST_ROLES = Arrays.asList("ROLE_USER", "ROLE_ADMIN");

    @BeforeEach
    void setUp() {
        jwtDto = new JwtDto();
        jwtDto.setSecret(TEST_SECRET);
        jwtDto.getAccess().setExpireTime(900_000L);
        jwtDto.getRefresh().setExpireTime(86_400_000L);

        jwtProvider = new JwtProvider(jwtDto);
    }

    @Test
    @DisplayName("Access Token 생성 시 Bearer 접두사가 포함되어야 한다")
    void createAccessToken_shouldIncludeBearerPrefix() {
        // when
        AccessToken accessToken = jwtProvider.createAccessToken(TEST_ENO, TEST_ROLES);

        // then
        assertThat(accessToken.getValue()).startsWith("Bearer ");
    }

    @Test
    @DisplayName("Refresh Token 생성 시 Bearer 접두사가 포함되어야 한다")
    void createRefreshToken_shouldIncludeBearerPrefix() {
        // when
        RefreshToken refreshToken = jwtProvider.createRefreshToken(TEST_ENO, TEST_ROLES);

        // then
        assertThat(refreshToken.getValue()).startsWith("Bearer ");
    }

    @Test
    @DisplayName("토큰에서 Subject(eno)를 정확히 추출해야 한다")
    void getSubject_shouldExtractEnoCorrectly() {
        // given
        AccessToken accessToken = jwtProvider.createAccessToken(TEST_ENO, TEST_ROLES);

        // when
        String extractedEno = jwtProvider.getSubject(accessToken);

        // then
        assertThat(extractedEno).isEqualTo(TEST_ENO);
    }

    @Test
    @DisplayName("Bearer 접두사 없이도 Subject를 추출할 수 있어야 한다")
    void getSubject_shouldExtractWithoutBearerPrefix() {
        // given
        AccessToken accessToken = jwtProvider.createAccessToken(TEST_ENO, TEST_ROLES);
        String tokenWithoutBearer = accessToken.getValue().substring("Bearer ".length());

        // when
        String extractedEno = jwtProvider.getSubject(tokenWithoutBearer);

        // then
        assertThat(extractedEno).isEqualTo(TEST_ENO);
    }

    @Test
    @DisplayName("Access Token의 카테고리는 'access'여야 한다")
    void getCategory_accessToken_shouldReturnAccess() {
        // given
        AccessToken accessToken = jwtProvider.createAccessToken(TEST_ENO, TEST_ROLES);

        // when
        String category = jwtProvider.getCategory(accessToken);

        // then
        assertThat(category).isEqualTo("access");
    }

    @Test
    @DisplayName("Refresh Token의 카테고리는 'refresh'여야 한다")
    void getCategory_refreshToken_shouldReturnRefresh() {
        // given
        RefreshToken refreshToken = jwtProvider.createRefreshToken(TEST_ENO, TEST_ROLES);

        // when
        String category = jwtProvider.getCategory(refreshToken);

        // then
        assertThat(category).isEqualTo("refresh");
    }

    @Test
    @DisplayName("토큰에서 역할 목록을 정확히 추출해야 한다")
    void getRoles_shouldExtractRolesCorrectly() {
        // given
        AccessToken accessToken = jwtProvider.createAccessToken(TEST_ENO, TEST_ROLES);

        // when
        List<String> extractedRoles = jwtProvider.getRoles(accessToken);

        // then
        assertThat(extractedRoles)
                .hasSize(2)
                .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    @DisplayName("유효한 토큰은 isValid가 true를 반환해야 한다")
    void isValid_validToken_shouldReturnTrue() {
        // given
        AccessToken accessToken = jwtProvider.createAccessToken(TEST_ENO, TEST_ROLES);

        // when
        boolean isValid = jwtProvider.isValid(accessToken);

        // then
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("잘못된 서명의 토큰은 isValid가 false를 반환해야 한다")
    void isValid_invalidSignature_shouldReturnFalse() {
        // given
        AccessToken accessToken = jwtProvider.createAccessToken(TEST_ENO, TEST_ROLES);
        String tamperedToken = accessToken.getValue() + "tampered";

        // when
        boolean isValid = jwtProvider.isValid(tamperedToken);

        // then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("잘못된 형식의 토큰은 isValid가 false를 반환해야 한다")
    void isValid_invalidFormat_shouldReturnFalse() {
        // given
        String invalidToken = "invalid.token.format";

        // when
        boolean isValid = jwtProvider.isValid(invalidToken);

        // then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("유효한 토큰은 isExpired가 false를 반환해야 한다")
    void isExpired_validToken_shouldReturnFalse() {
        // given
        AccessToken accessToken = jwtProvider.createAccessToken(TEST_ENO, TEST_ROLES);

        // when
        boolean isExpired = jwtProvider.isExpired(accessToken);

        // then
        assertThat(isExpired).isFalse();
    }

    @Test
    @DisplayName("만료된 토큰은 isExpired가 true를 반환해야 한다")
    void isExpired_expiredToken_shouldReturnTrue() {
        // given
        jwtDto.getAccess().setExpireTime(1L);
        JwtProvider expiredProvider = new JwtProvider(jwtDto);
        AccessToken expiredToken = expiredProvider.createAccessToken(TEST_ENO, TEST_ROLES);

        // 토큰 만료 대기
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // when
        boolean isExpired = expiredProvider.isExpired(expiredToken);

        // then
        assertThat(isExpired).isTrue();
    }

    @Test
    @DisplayName("유효한 토큰의 남은 시간은 0보다 커야 한다")
    void getRemainingTime_validToken_shouldReturnPositiveValue() {
        // given
        AccessToken accessToken = jwtProvider.createAccessToken(TEST_ENO, TEST_ROLES);

        // when
        long remainingTime = jwtProvider.getRemainingTime(accessToken);

        // then
        assertThat(remainingTime).isPositive();
        assertThat(remainingTime).isLessThanOrEqualTo(900_000L);
    }

    @Test
    @DisplayName("만료된 토큰의 남은 시간은 0이어야 한다")
    void getRemainingTime_expiredToken_shouldReturnZero() {
        // given
        jwtDto.getAccess().setExpireTime(1L);
        JwtProvider expiredProvider = new JwtProvider(jwtDto);
        AccessToken expiredToken = expiredProvider.createAccessToken(TEST_ENO, TEST_ROLES);

        // 토큰 만료 대기
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // when
        long remainingTime = expiredProvider.getRemainingTime(expiredToken);

        // then
        assertThat(remainingTime).isZero();
    }

    @Test
    @DisplayName("Access Token의 만료 시간은 설정값과 일치해야 한다")
    void createAccessToken_shouldHaveCorrectExpireTime() {
        // given
        long expectedExpireTime = 900_000L;

        // when
        AccessToken accessToken = jwtProvider.createAccessToken(TEST_ENO, TEST_ROLES);
        long remainingTime = jwtProvider.getRemainingTime(accessToken);

        // then
        // 토큰 생성 시간 오차 고려
        assertThat(remainingTime).isBetween(expectedExpireTime - 2000, expectedExpireTime);
    }

    @Test
    @DisplayName("Refresh Token의 만료 시간은 설정값과 일치해야 한다")
    void createRefreshToken_shouldHaveCorrectExpireTime() {
        // given
        long expectedExpireTime = 86_400_000L;

        // when
        RefreshToken refreshToken = jwtProvider.createRefreshToken(TEST_ENO, TEST_ROLES);
        long remainingTime = jwtProvider.getRemainingTime(refreshToken);

        // then
        // 토큰 생성 시간 오차 고려
        assertThat(remainingTime).isBetween(expectedExpireTime - 2000, expectedExpireTime);
    }
}