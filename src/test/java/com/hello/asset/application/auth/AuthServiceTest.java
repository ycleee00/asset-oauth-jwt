package com.hello.asset.application.auth;

import com.hello.asset.domain.auth.model.vo.AccessToken;
import com.hello.asset.domain.auth.model.vo.RefreshToken;
import com.hello.asset.infrastructure.redis.model.RedisPrefix;
import com.hello.asset.infrastructure.redis.service.RedisTokenService;
import com.hello.asset.infrastructure.security.jwt.dto.JwtDto;
import com.hello.asset.infrastructure.security.jwt.provider.JwtProvider;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService 단위 테스트")
class AuthServiceTest {

    @Mock
    private JwtProvider jwtProvider;

    @Mock
    private JwtDto jwtDto;

    @Mock
    private RedisTokenService redisTokenService;

    @Mock
    private RedissonClient redissonClient;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private RLock lock;

    @InjectMocks
    private AuthService authService;

    private static final String TEST_ENO = "abc123def456";
    private static final List<String> TEST_ROLES = Arrays.asList("ROLE_USER", "ROLE_ADMIN");
    private static final String TEST_REFRESH_TOKEN = "Bearer test.refresh.token";
    private static final String TEST_ACCESS_TOKEN = "Bearer test.access.token";
    private static final String TEST_REDIS_KEY = "test-redis-key-12345678901234567890";
    private static final String TEST_ACCESS_CODE = "test-access-code";

    @BeforeEach
    void setUp() {
        JwtDto.Access access = new JwtDto.Access();
        access.setExpireTime(900000L);
        JwtDto.Refresh refresh = new JwtDto.Refresh();
        refresh.setExpireTime(86400000L);

        lenient().when(jwtDto.getAccess()).thenReturn(access);
        lenient().when(jwtDto.getRefresh()).thenReturn(refresh);
    }

    @Test
    @DisplayName("로그아웃 시 리프레시 토큰을 블랙리스트에 추가하고 쿠키를 삭제해야 한다")
    void logout_shouldBlacklistTokenAndDeleteCookie() {
        // given
        Cookie refreshCookie = new Cookie("refresh", TEST_REDIS_KEY);
        given(request.getCookies()).willReturn(new Cookie[]{refreshCookie});
        given(redisTokenService.get(RedisPrefix.REFRESH, TEST_REDIS_KEY)).willReturn(TEST_REFRESH_TOKEN);
        given(jwtProvider.isValid(TEST_REFRESH_TOKEN)).willReturn(true);
        given(jwtProvider.getCategory(TEST_REFRESH_TOKEN)).willReturn("refresh");
        given(jwtProvider.getRemainingTime(TEST_REFRESH_TOKEN)).willReturn(3600000L);

        // when
        authService.logout(request, response);

        // then
        verify(redisTokenService).saveBlacklist(TEST_REFRESH_TOKEN, 3600000L);
        verify(redisTokenService).delete(RedisPrefix.REFRESH, TEST_REDIS_KEY);
        verify(response).addCookie(any(Cookie.class));
        verify(response).setStatus(HttpStatus.OK.value());
    }

    @Test
    @DisplayName("로그아웃 시 쿠키가 없으면 정상 처리되어야 한다")
    void logout_shouldHandleNoCookieGracefully() {
        // given
        given(request.getCookies()).willReturn(null);

        // when
        authService.logout(request, response);

        // then
        verify(redisTokenService, never()).saveBlacklist(anyString(), anyLong());
        verify(response).addCookie(any(Cookie.class));
        verify(response).setStatus(HttpStatus.OK.value());
    }

    @Test
    @DisplayName("로그아웃 시 유효하지 않은 토큰이면 블랙리스트에 추가하지 않아야 한다")
    void logout_shouldNotBlacklistInvalidToken() {
        // given
        Cookie refreshCookie = new Cookie("refresh", TEST_REDIS_KEY);
        given(request.getCookies()).willReturn(new Cookie[]{refreshCookie});
        given(redisTokenService.get(RedisPrefix.REFRESH, TEST_REDIS_KEY)).willReturn(TEST_REFRESH_TOKEN);
        given(jwtProvider.isValid(TEST_REFRESH_TOKEN)).willReturn(false);

        // when
        authService.logout(request, response);

        // then
        verify(redisTokenService, never()).saveBlacklist(anyString(), anyLong());
        verify(response).addCookie(any(Cookie.class));
        verify(response).setStatus(HttpStatus.OK.value());
    }

    @Test
    @DisplayName("토큰 재발급 시 새로운 액세스/리프레시 토큰을 발급해야 한다")
    void reissueToken_shouldIssueNewTokens() throws InterruptedException {
        // given
        Cookie refreshCookie = new Cookie("refresh", TEST_REDIS_KEY);
        given(request.getCookies()).willReturn(new Cookie[]{refreshCookie});
        given(redissonClient.getLock(anyString())).willReturn(lock);
        given(lock.tryLock(10, 5, TimeUnit.SECONDS)).willReturn(true);
        given(lock.isHeldByCurrentThread()).willReturn(true);
        given(redisTokenService.get(RedisPrefix.REFRESH, TEST_REDIS_KEY)).willReturn(TEST_REFRESH_TOKEN);
        given(redisTokenService.isBlacklisted(TEST_REFRESH_TOKEN)).willReturn(false);
        given(jwtProvider.isValid(TEST_REFRESH_TOKEN)).willReturn(true);
        given(jwtProvider.getCategory(TEST_REFRESH_TOKEN)).willReturn("refresh");
        given(jwtProvider.getSubject(TEST_REFRESH_TOKEN)).willReturn(TEST_ENO);
        given(jwtProvider.getRoles(TEST_REFRESH_TOKEN)).willReturn(TEST_ROLES);
        given(jwtProvider.getRemainingTime(TEST_REFRESH_TOKEN)).willReturn(3600000L);
        given(redisTokenService.delete(RedisPrefix.REFRESH, TEST_REDIS_KEY)).willReturn(true);
        given(jwtProvider.createAccessToken(TEST_ENO, TEST_ROLES)).willReturn(AccessToken.from(TEST_ACCESS_TOKEN));
        given(jwtProvider.createRefreshToken(TEST_ENO, TEST_ROLES)).willReturn(RefreshToken.from(TEST_REFRESH_TOKEN));
        given(redisTokenService.saveAndGetKey(eq(RedisPrefix.REFRESH), eq(TEST_REFRESH_TOKEN), anyLong()))
                .willReturn("new-redis-key");

        // when
        authService.reissueToken(request, response);

        // then
        verify(redisTokenService).saveBlacklist(TEST_REFRESH_TOKEN, 3600000L);
        verify(jwtProvider).createAccessToken(TEST_ENO, TEST_ROLES);
        verify(jwtProvider).createRefreshToken(TEST_ENO, TEST_ROLES);
        verify(response).setHeader("Authorization", TEST_ACCESS_TOKEN);
        verify(response).addCookie(any(Cookie.class));
        verify(response).setStatus(HttpStatus.OK.value());
        verify(lock).unlock();
    }

    @Test
    @DisplayName("토큰 재발급 시 쿠키가 없으면 UNAUTHORIZED를 반환해야 한다")
    void reissueToken_shouldReturnUnauthorizedWhenNoCookie() {
        // given
        given(request.getCookies()).willReturn(null);

        // when
        authService.reissueToken(request, response);

        // then
        verify(response).setStatus(HttpStatus.UNAUTHORIZED.value());
        verify(redisTokenService, never()).get(any(), anyString());
    }

    @Test
    @DisplayName("토큰 재발급 시 Redis에 토큰이 없으면 UNAUTHORIZED를 반환해야 한다")
    void reissueToken_shouldReturnUnauthorizedWhenTokenNotInRedis() throws InterruptedException {
        // given
        Cookie refreshCookie = new Cookie("refresh", TEST_REDIS_KEY);
        given(request.getCookies()).willReturn(new Cookie[]{refreshCookie});
        given(redissonClient.getLock(anyString())).willReturn(lock);
        given(lock.tryLock(10, 5, TimeUnit.SECONDS)).willReturn(true);
        given(lock.isHeldByCurrentThread()).willReturn(true);
        given(redisTokenService.get(RedisPrefix.REFRESH, TEST_REDIS_KEY)).willReturn(null);

        // when
        authService.reissueToken(request, response);

        // then
        verify(response).setStatus(HttpStatus.UNAUTHORIZED.value());
        verify(jwtProvider, never()).isValid(anyString());
        verify(lock).unlock();
    }

    @Test
    @DisplayName("토큰 재발급 시 블랙리스트된 토큰이면 UNAUTHORIZED를 반환해야 한다")
    void reissueToken_shouldReturnUnauthorizedWhenTokenBlacklisted() throws InterruptedException {
        // given
        Cookie refreshCookie = new Cookie("refresh", TEST_REDIS_KEY);
        given(request.getCookies()).willReturn(new Cookie[]{refreshCookie});
        given(redissonClient.getLock(anyString())).willReturn(lock);
        given(lock.tryLock(10, 5, TimeUnit.SECONDS)).willReturn(true);
        given(lock.isHeldByCurrentThread()).willReturn(true);
        given(redisTokenService.get(RedisPrefix.REFRESH, TEST_REDIS_KEY)).willReturn(TEST_REFRESH_TOKEN);
        given(redisTokenService.isBlacklisted(TEST_REFRESH_TOKEN)).willReturn(true);

        // when
        authService.reissueToken(request, response);

        // then
        verify(response).setStatus(HttpStatus.UNAUTHORIZED.value());
        verify(jwtProvider, never()).createAccessToken(anyString(), anyList());
        verify(lock).unlock();
    }

    @Test
    @DisplayName("토큰 재발급 시 유효하지 않은 토큰이면 UNAUTHORIZED를 반환해야 한다")
    void reissueToken_shouldReturnUnauthorizedWhenTokenInvalid() throws InterruptedException {
        // given
        Cookie refreshCookie = new Cookie("refresh", TEST_REDIS_KEY);
        given(request.getCookies()).willReturn(new Cookie[]{refreshCookie});
        given(redissonClient.getLock(anyString())).willReturn(lock);
        given(lock.tryLock(10, 5, TimeUnit.SECONDS)).willReturn(true);
        given(lock.isHeldByCurrentThread()).willReturn(true);
        given(redisTokenService.get(RedisPrefix.REFRESH, TEST_REDIS_KEY)).willReturn(TEST_REFRESH_TOKEN);
        given(redisTokenService.isBlacklisted(TEST_REFRESH_TOKEN)).willReturn(false);
        given(jwtProvider.isValid(TEST_REFRESH_TOKEN)).willReturn(false);

        // when
        authService.reissueToken(request, response);

        // then
        verify(response).setStatus(HttpStatus.UNAUTHORIZED.value());
        verify(jwtProvider, never()).createAccessToken(anyString(), anyList());
        verify(lock).unlock();
    }

    @Test
    @DisplayName("토큰 재발급 시 카테고리가 refresh가 아니면 UNAUTHORIZED를 반환해야 한다")
    void reissueToken_shouldReturnUnauthorizedWhenCategoryNotRefresh() throws InterruptedException {
        // given
        Cookie refreshCookie = new Cookie("refresh", TEST_REDIS_KEY);
        given(request.getCookies()).willReturn(new Cookie[]{refreshCookie});
        given(redissonClient.getLock(anyString())).willReturn(lock);
        given(lock.tryLock(10, 5, TimeUnit.SECONDS)).willReturn(true);
        given(lock.isHeldByCurrentThread()).willReturn(true);
        given(redisTokenService.get(RedisPrefix.REFRESH, TEST_REDIS_KEY)).willReturn(TEST_REFRESH_TOKEN);
        given(redisTokenService.isBlacklisted(TEST_REFRESH_TOKEN)).willReturn(false);
        given(jwtProvider.isValid(TEST_REFRESH_TOKEN)).willReturn(true);
        given(jwtProvider.getCategory(TEST_REFRESH_TOKEN)).willReturn("access");

        // when
        authService.reissueToken(request, response);

        // then
        verify(response).setStatus(HttpStatus.UNAUTHORIZED.value());
        verify(jwtProvider, never()).createAccessToken(anyString(), anyList());
        verify(lock).unlock();
    }

    @Test
    @DisplayName("토큰 재발급 시 Lock 획득 실패하면 TOO_MANY_REQUESTS를 반환해야 한다")
    void reissueToken_shouldReturnTooManyRequestsWhenLockFailed() throws InterruptedException {
        // given
        Cookie refreshCookie = new Cookie("refresh", TEST_REDIS_KEY);
        given(request.getCookies()).willReturn(new Cookie[]{refreshCookie});
        given(redissonClient.getLock(anyString())).willReturn(lock);
        given(lock.tryLock(10, 5, TimeUnit.SECONDS)).willReturn(false);

        // when
        authService.reissueToken(request, response);

        // then
        verify(response).setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        verify(redisTokenService, never()).get(any(), anyString());
    }

    @Test
    @DisplayName("토큰 교환 시 Redis에서 액세스 토큰을 조회하고 삭제해야 한다")
    void getExchangeToken_shouldGetAndDeleteToken() {
        // given
        given(redisTokenService.get(RedisPrefix.ACCESS, TEST_ACCESS_CODE)).willReturn(TEST_ACCESS_TOKEN);

        // when
        String exchangedToken = authService.getExchangeToken(TEST_ACCESS_CODE);

        // then
        assertThat(exchangedToken).isEqualTo(TEST_ACCESS_TOKEN);
        verify(redisTokenService).get(RedisPrefix.ACCESS, TEST_ACCESS_CODE);
        verify(redisTokenService).delete(RedisPrefix.ACCESS, TEST_ACCESS_CODE);
    }

    @Test
    @DisplayName("토큰 교환 시 Redis에 토큰이 없으면 null을 반환해야 한다")
    void getExchangeToken_shouldReturnNullWhenTokenNotFound() {
        // given
        given(redisTokenService.get(RedisPrefix.ACCESS, TEST_ACCESS_CODE)).willReturn(null);

        // when
        String exchangedToken = authService.getExchangeToken(TEST_ACCESS_CODE);

        // then
        assertThat(exchangedToken).isNull();
        verify(redisTokenService).get(RedisPrefix.ACCESS, TEST_ACCESS_CODE);
        verify(redisTokenService, never()).delete(any(), anyString());
    }

    @Test
    @DisplayName("토큰 재발급 시 Redis 삭제 실패하면 UNAUTHORIZED를 반환해야 한다")
    void reissueToken_shouldReturnUnauthorizedWhenDeleteFailed() throws InterruptedException {
        // given
        Cookie refreshCookie = new Cookie("refresh", TEST_REDIS_KEY);
        given(request.getCookies()).willReturn(new Cookie[]{refreshCookie});
        given(redissonClient.getLock(anyString())).willReturn(lock);
        given(lock.tryLock(10, 5, TimeUnit.SECONDS)).willReturn(true);
        given(lock.isHeldByCurrentThread()).willReturn(true);
        given(redisTokenService.get(RedisPrefix.REFRESH, TEST_REDIS_KEY)).willReturn(TEST_REFRESH_TOKEN);
        given(redisTokenService.isBlacklisted(TEST_REFRESH_TOKEN)).willReturn(false);
        given(jwtProvider.isValid(TEST_REFRESH_TOKEN)).willReturn(true);
        given(jwtProvider.getCategory(TEST_REFRESH_TOKEN)).willReturn("refresh");
        given(redisTokenService.delete(RedisPrefix.REFRESH, TEST_REDIS_KEY)).willReturn(false);

        // when
        authService.reissueToken(request, response);

        // then
        verify(response).setStatus(HttpStatus.UNAUTHORIZED.value());
        verify(jwtProvider, never()).createAccessToken(anyString(), anyList());
        verify(lock).unlock();
    }

    @Test
    @DisplayName("로그아웃 시 만료된 토큰은 블랙리스트에 추가하지 않아야 한다")
    void logout_shouldNotBlacklistExpiredToken() {
        // given
        Cookie refreshCookie = new Cookie("refresh", TEST_REDIS_KEY);
        given(request.getCookies()).willReturn(new Cookie[]{refreshCookie});
        given(redisTokenService.get(RedisPrefix.REFRESH, TEST_REDIS_KEY)).willReturn(TEST_REFRESH_TOKEN);
        given(jwtProvider.isValid(TEST_REFRESH_TOKEN)).willReturn(true);
        given(jwtProvider.getCategory(TEST_REFRESH_TOKEN)).willReturn("refresh");
        given(jwtProvider.getRemainingTime(TEST_REFRESH_TOKEN)).willReturn(0L);

        // when
        authService.logout(request, response);

        // then
        verify(redisTokenService, never()).saveBlacklist(anyString(), anyLong());
        verify(redisTokenService).delete(RedisPrefix.REFRESH, TEST_REDIS_KEY);
        verify(response).setStatus(HttpStatus.OK.value());
    }

    @Test
    @DisplayName("OAuth2 토큰을 저장하고 Redis 키 배열을 반환해야 한다")
    void saveOAuth2Tokens_shouldSaveAndReturnKeys() {
        // given
        String accessToken = "Bearer test.access.token";
        String refreshToken = "Bearer test.refresh.token";
        long accessExpireTime = 60000L;
        long refreshExpireTime = 86400000L;
        String expectedAccessCode = "access-code-12345";
        String expectedRefreshCode = "refresh-code-67890";

        given(redisTokenService.saveAndGetKey(RedisPrefix.ACCESS, accessToken, accessExpireTime))
                .willReturn(expectedAccessCode);
        given(redisTokenService.saveAndGetKey(RedisPrefix.REFRESH, refreshToken, refreshExpireTime))
                .willReturn(expectedRefreshCode);

        // when
        String[] codes = authService.saveTokensAndGetCodes(accessToken, refreshToken, accessExpireTime, refreshExpireTime);

        // then
        assertThat(codes).isNotNull();
        assertThat(codes).hasSize(2);
        assertThat(codes[0]).isEqualTo(expectedAccessCode);
        assertThat(codes[1]).isEqualTo(expectedRefreshCode);
        verify(redisTokenService).saveAndGetKey(RedisPrefix.ACCESS, accessToken, accessExpireTime);
        verify(redisTokenService).saveAndGetKey(RedisPrefix.REFRESH, refreshToken, refreshExpireTime);
    }

    @Test
    @DisplayName("OAuth2 토큰 저장 시 올바른 순서로 Redis 키를 반환해야 한다")
    void saveOAuth2Tokens_shouldReturnKeysInCorrectOrder() {
        // given
        String accessToken = "Bearer access.token";
        String refreshToken = "Bearer refresh.token";
        long accessExpireTime = 60000L;
        long refreshExpireTime = 86400000L;

        given(redisTokenService.saveAndGetKey(RedisPrefix.ACCESS, accessToken, accessExpireTime))
                .willReturn("key-1");
        given(redisTokenService.saveAndGetKey(RedisPrefix.REFRESH, refreshToken, refreshExpireTime))
                .willReturn("key-2");

        // when
        String[] codes = authService.saveTokensAndGetCodes(accessToken, refreshToken, accessExpireTime, refreshExpireTime);

        // then
        assertThat(codes[0]).isEqualTo("key-1");
        assertThat(codes[1]).isEqualTo("key-2");
    }
}