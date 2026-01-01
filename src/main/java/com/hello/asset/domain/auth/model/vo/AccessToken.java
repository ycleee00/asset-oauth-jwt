package com.hello.asset.domain.auth.model.vo;

import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
public class AccessToken extends Token {

    private AccessToken(String value) {
        super(value);
    }

    /**
     * 문자열로부터 AccessToken을 생성하는 팩토리 메서드
     *
     * @param value "Bearer " 접두사를 포함한 Access Token 문자열
     * @return 생성된 AccessToken 객체
     * @throws IllegalArgumentException 토큰이 null, 공백이거나 "Bearer " 접두사가 없는 경우
     */
    public static AccessToken from(String value) {
        return new AccessToken(value);
    }

    /**
     * "Bearer " 접두사 없이 순수 JWT 문자열로부터 AccessToken을 생성하는 팩토리 메서드
     *
     * @param jwtToken "Bearer " 접두사가 없는 순수 JWT 문자열
     * @return 생성된 AccessToken 객체 ("Bearer " 접두사가 자동으로 추가됨)
     * @throws IllegalArgumentException 토큰이 null이거나 공백인 경우
     */
    public static AccessToken fromRaw(String jwtToken) {
        if (jwtToken == null || jwtToken.isBlank()) {
            throw new IllegalArgumentException("JWT token cannot be null or empty");
        }
        return new AccessToken(BEARER_PREFIX + jwtToken);
    }
}