package com.hello.asset.application.auth;

import com.hello.asset.infrastructure.redis.model.RedisPrefix;
import com.hello.asset.infrastructure.redis.service.RedisTokenService;
import com.hello.asset.infrastructure.security.jwt.dto.JwtDto;
import com.hello.asset.infrastructure.security.jwt.provider.JwtProvider;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static com.hello.asset.infrastructure.common.utils.CookieUtils.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final JwtProvider jwtProvider;
    private final JwtDto jwtDto;
    private final RedisTokenService redisTokenService;
    private final RedissonClient redissonClient;

    private static final String AUTHORIZATION = "Authorization";

    /**
     * 로그아웃 처리
     * 리프레시 토큰을 블랙리스트에 추가하고 Redis와 쿠키에서 삭제
     *
     * @param request  HTTP 요청 객체
     * @param response HTTP 응답 객체
     */
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        getRefreshTokenFromCookie(request)
                .ifPresent(refreshToken -> {
            if (jwtProvider.isValid(refreshToken)) {
                String category = jwtProvider.getCategory(refreshToken);

                if ("refresh".equals(category)) {
                    blacklistTokenIfNotExpired(refreshToken);
                    deleteRefreshTokenFromRedis(request);
                } else {
                    log.warn("Logout attempted with non-refresh token, category: {}", category);
                }
            }
        });

        response.addCookie(deleteCookie("refresh", null));
        response.setStatus(HttpStatus.OK.value());
    }

    /**
     * 리프레시 토큰을 사용하여 새로운 액세스/리프레시 토큰 재발급
     * Redisson 분산 락을 사용하여 동시 재발급 요청 방지
     * 기존 리프레시 토큰은 블랙리스트에 추가하여 재사용 방지
     *
     * @param request  HTTP 요청 객체
     * @param response HTTP 응답 객체
     */
    public void reissueToken(HttpServletRequest request, HttpServletResponse response) {
        Optional<String> cookieOpt = getCookie(request, "refresh")
                .map(Cookie::getValue)
                .filter(StringUtils::hasText);

        if (cookieOpt.isEmpty()) {
            log.warn("Refresh cookie not found");
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return;
        }

        String redisKey = cookieOpt.get();

        String lockKey = "lock:refresh:" + redisKey;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean acquired = lock.tryLock(10, 5, TimeUnit.SECONDS);

            if (!acquired) {
                log.error("Failed to acquire lock for refresh token: {}", redisKey);
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                return;
            }

            String oldRefreshToken = redisTokenService.get(RedisPrefix.REFRESH, redisKey);
            if (!StringUtils.hasText(oldRefreshToken)) {
                log.warn("Refresh token not found in Redis for key: {}", redisKey);
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                return;
            }

            if (!isRefreshTokenValid(oldRefreshToken, response)) {
                return;
            }

            boolean deleted = redisTokenService.delete(RedisPrefix.REFRESH, redisKey);
            if (!deleted) {
                log.warn("Refresh token already deleted");
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                return;
            }

            blacklistTokenIfNotExpired(oldRefreshToken);

            String userEno = jwtProvider.getSubject(oldRefreshToken);
            List<String> roles = jwtProvider.getRoles(oldRefreshToken);

            String accessToken = jwtProvider.createAccessToken(userEno, roles).getValue();
            String refreshToken = jwtProvider.createRefreshToken(userEno, roles).getValue();
            String refreshCode = redisTokenService.saveAndGetKey(RedisPrefix.REFRESH, refreshToken, jwtDto.getRefresh().getExpireTime());

            response.setHeader(AUTHORIZATION, accessToken);
            response.addCookie(createCookie("refresh", refreshCode));
            response.setStatus(HttpStatus.OK.value());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Thread interrupted while waiting for lock", e);
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.debug("Lock released for key: {}", lockKey);
            }
        }
    }

    /**
     * 토큰이 만료되지 않았으면 블랙리스트에 추가
     *
     * @param token 블랙리스트에 추가할 토큰
     */
    private void blacklistTokenIfNotExpired(String token) {
        long remainingTime = jwtProvider.getRemainingTime(token);
        if (remainingTime > 0) {
            redisTokenService.saveBlacklist(token, remainingTime);
        }
    }

    /**
     * 리프레시 토큰의 유효성 검증
     * 블랙리스트 여부, 서명 유효성, 토큰 카테고리 확인
     *
     * @param token    검증할 리프레시 토큰
     * @param response HTTP 응답 객체
     * @return 유효하면 true, 아니면 false
     */
    private boolean isRefreshTokenValid(String token, HttpServletResponse response) {
        if (redisTokenService.isBlacklisted(token)) {
            log.warn("Refresh token is blacklisted");
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return false;
        }

        if (!jwtProvider.isValid(token)) {
            log.warn("Invalid refresh token");
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return false;
        }

        String category = jwtProvider.getCategory(token);
        if (!"refresh".equals(category)) {
            log.warn("Token category is not 'refresh': {}", category);
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return false;
        }

        return true;
    }

    /**
     * 쿠키에서 Redis 키를 조회하여 실제 토큰을 가져옴
     *
     * @param request    HTTP 요청 객체
     * @param cookieName 쿠키 이름
     * @param prefix     Redis 프리픽스
     * @return 조회된 토큰을 담은 Optional 객체
     */
    private Optional<String> getTokenFromCookie(HttpServletRequest request, String cookieName, RedisPrefix prefix) {
        return getCookie(request, cookieName)
                .map(Cookie::getValue)
                .filter(StringUtils::hasText)
                .map(redisKey -> redisTokenService.get(prefix, redisKey))
                .filter(StringUtils::hasText);
    }

    /**
     * 쿠키에서 액세스 토큰을 조회
     *
     * @param request HTTP 요청 객체
     * @return 조회된 액세스 토큰을 담은 Optional 객체
     */
    private Optional<String> getAccessTokenFromCookie(HttpServletRequest request) {
        return getTokenFromCookie(request, "access", RedisPrefix.ACCESS);
    }

    /**
     * 쿠키에서 리프레시 토큰을 조회
     *
     * @param request HTTP 요청 객체
     * @return 조회된 리프레시 토큰을 담은 Optional 객체
     */
    private Optional<String> getRefreshTokenFromCookie(HttpServletRequest request) {
        return getTokenFromCookie(request, "refresh", RedisPrefix.REFRESH);
    }

    /**
     * 쿠키의 Redis 키를 사용하여 Redis에서 토큰 삭제
     *
     * @param request    HTTP 요청 객체
     * @param cookieName 쿠키 이름
     * @param prefix     Redis 프리픽스
     */
    private void deleteTokenFromRedis(HttpServletRequest request, String cookieName, RedisPrefix prefix) {
        getCookie(request, cookieName)
                .map(Cookie::getValue)
                .filter(StringUtils::hasText)
                .ifPresent(redisKey -> redisTokenService.delete(prefix, redisKey));
    }

    /**
     * Redis에서 액세스 토큰 삭제
     *
     * @param request HTTP 요청 객체
     */
    private void deleteAccessTokenFromRedis(HttpServletRequest request) {
        deleteTokenFromRedis(request, "access", RedisPrefix.ACCESS);
    }

    /**
     * Redis에서 리프레시 토큰 삭제
     *
     * @param request HTTP 요청 객체
     */
    private void deleteRefreshTokenFromRedis(HttpServletRequest request) {
        deleteTokenFromRedis(request, "refresh", RedisPrefix.REFRESH);
    }

    /**
     * OAuth2 콜백 후 생성된 임시 코드를 액세스 토큰으로 교환
     * 코드는 일회성으로 사용 후 Redis에서 삭제
     *
     * @param accessCode OAuth2 콜백에서 받은 임시 코드
     * @return 액세스 토큰, 존재하지 않으면 null
     */
    public String getExchangeToken(String accessCode) {
        String accessToken = redisTokenService.get(RedisPrefix.ACCESS, accessCode);
        if (!StringUtils.hasText(accessToken)) {
            log.warn("Access token not found in Redis for code: {}", accessCode);
            return null;
        }

        redisTokenService.delete(RedisPrefix.ACCESS, accessCode);

        return accessToken;
    }

    /**
     * OAuth2 인증 성공 시 액세스 토큰과 리프레시 토큰을 Redis에 저장
     * 두 토큰 저장이 하나의 트랜잭션으로 처리되어 원자성 보장
     *
     * @param accessToken       저장할 액세스 토큰
     * @param refreshToken      저장할 리프레시 토큰
     * @param accessExpireTime  액세스 토큰 만료 시간 (밀리초)
     * @param refreshExpireTime 리프레시 토큰 만료 시간 (밀리초)
     * @return 저장된 토큰의 Redis 키를 담은 배열 [accessCode, refreshCode]
     */
    public String[] saveTokensAndGetCodes(String accessToken, String refreshToken, long accessExpireTime, long refreshExpireTime) {
        String accessCode = redisTokenService.saveAndGetKey(RedisPrefix.ACCESS, accessToken, accessExpireTime);
        String refreshCode = redisTokenService.saveAndGetKey(RedisPrefix.REFRESH, refreshToken, refreshExpireTime);

        return new String[]{accessCode, refreshCode};
    }
}
