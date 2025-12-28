package com.hello.asset.global.oauth.provider;

import com.hello.asset.global.oauth.dto.JwtTokenDto;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtProvider {

    private final JwtTokenDto jwtTokenDto;
    private final SecretKey secretKey;

    private static final String BEARER_PREFIX = "Bearer ";

    public JwtProvider(JwtTokenDto jwtTokenDto) {
        this.jwtTokenDto = jwtTokenDto;
        this.secretKey = new SecretKeySpec(jwtTokenDto.getSecret().getBytes(StandardCharsets.UTF_8),
                Jwts.SIG.HS256.key().build().getAlgorithm());
    }

    /**
     * JWT 토큰을 파싱하여 Claims 추출
     * "Bearer " 접두사가 있으면 제거 후 파싱
     *
     * @param token JWT 토큰 문자열
     * @return 파싱된 Claims 객체
     */
    private Claims parseClaims(String token) {
        String actualToken = token.startsWith(BEARER_PREFIX)
                ? token.substring(BEARER_PREFIX.length())
                : token;

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(actualToken)
                .getPayload();
    }

    /**
     * JWT 토큰에서 Subject (사용자 eno) 추출
     *
     * @param token JWT 토큰
     * @return 사용자 고유번호 (eno)
     */
    public String getSubject(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * JWT 토큰에서 카테고리 (access/refresh) 추출
     *
     * @param token JWT 토큰
     * @return 토큰 카테고리 ("access" 또는 "refresh")
     */
    public String getCategory(String token) {
        return parseClaims(token).get("category", String.class);
    }

    /**
     * JWT 토큰에서 사용자 역할 목록 추출
     *
     * @param token JWT 토큰
     * @return 역할 문자열 리스트
     */
    public List<String> getRoles(String token) {
        List<?> roles = parseClaims(token).get("roles", List.class);
        if (roles == null) {
            return Collections.emptyList();
        }

        return roles.stream()
                .map(Object::toString)
                .collect(Collectors.toList());
    }

    /**
     * JWT 토큰의 유효성 검증
     * 서명 검증 및 형식 유효성 확인
     *
     * @param token JWT 토큰
     * @return 유효하면 true, 아니면 false
     */
    public boolean isValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * JWT 토큰의 만료 여부 확인
     *
     * @param token JWT 토큰
     * @return 만료되었으면 true, 아니면 false
     */
    public boolean isExpired(String token) {
        try {
            Date expiration = parseClaims(token).getExpiration();
            return expiration == null || expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }

    /**
     * JWT 토큰의 남은 유효 시간 계산
     *
     * @param token JWT 토큰
     * @return 남은 시간 (밀리초), 만료되었으면 0
     */
    public long getRemainingTime(String token) {
        try {
            Date expiration = parseClaims(token).getExpiration();
            return expiration == null
                    ? 0
                    : expiration.getTime() - System.currentTimeMillis();
        } catch (ExpiredJwtException e) {
            return 0;
        }
    }

    /**
     * JWT 토큰 생성
     *
     * @param category    토큰 카테고리 ("access" 또는 "refresh")
     * @param userEno     사용자 고유번호
     * @param roles       사용자 역할 목록
     * @param expiredTime 만료 시간 (밀리초)
     * @return 생성된 JWT 토큰
     */
    public String createJwt(String category, String userEno, List<String> roles, long expiredTime) {
        return Jwts.builder()
                .subject(userEno)
                .claim("category", category)
                .claim("roles", roles)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiredTime))
                .signWith(secretKey)
                .compact();
    }

    /**
     * 액세스 토큰 생성
     * "Bearer " 접두사가 포함된 토큰 반환
     *
     * @param userEno 사용자 고유번호
     * @param roles   사용자 역할 목록
     * @return "Bearer " 접두사를 포함한 액세스 토큰
     */
    public String createAccessToken(String userEno, List<String> roles) {
        String accessToken = createJwt(
                "access",
                userEno,
                roles,
                jwtTokenDto.getAccess().getExpireTime());

        return BEARER_PREFIX + accessToken;
    }

    /**
     * 리프레시 토큰 생성
     * "Bearer " 접두사가 포함된 토큰 반환
     *
     * @param userEno 사용자 고유번호
     * @param roles   사용자 역할 목록
     * @return "Bearer " 접두사를 포함한 리프레시 토큰
     */
    public String createRefreshToken(String userEno, List<String> roles) {
        String refreshToken = createJwt(
                "refresh",
                userEno,
                roles,
                jwtTokenDto.getRefresh().getExpireTime());

        return BEARER_PREFIX + refreshToken;
    }
}
