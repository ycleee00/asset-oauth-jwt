package com.hello.asset.domain.auth.model.vo;

import lombok.Getter;

import java.util.Objects;

@Getter
public abstract class Token {

    protected static final String BEARER_PREFIX = "Bearer ";

    private final String value;

    /**
     * Token 생성자
     *
     * @param value "Bearer " 접두사를 포함한 토큰 문자열
     * @throws IllegalArgumentException 토큰이 null, 공백이거나 "Bearer " 접두사가 없는 경우
     */
    protected Token(String value) {
        validate(value);
        this.value = value;
    }

    /**
     * 토큰 값의 유효성 검증
     *
     * @param value 검증할 토큰 값
     * @throws IllegalArgumentException 토큰이 null, 공백이거나 "Bearer " 접두사가 없는 경우
     */
    private void validate(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Token value cannot be null or empty");
        }

        if (!value.startsWith(BEARER_PREFIX)) {
            throw new IllegalArgumentException("Token must start with 'Bearer ' prefix");
        }

        String actualToken = value.substring(BEARER_PREFIX.length());
        if (actualToken.isBlank()) {
            throw new IllegalArgumentException("Token value after 'Bearer ' prefix cannot be empty");
        }
    }

    /**
     * "Bearer " 접두사를 제거한 실제 JWT 토큰 문자열을 반환
     *
     * @return 접두사가 제거된 JWT 토큰
     */
    public String getActualToken() {
        return value.substring(BEARER_PREFIX.length());
    }

    /**
     * 토큰의 문자열 표현을 반환
     * 보안을 위해 토큰의 앞 10자와 뒤 10자만 표시
     *
     * @return 마스킹된 토큰 문자열
     */
    @Override
    public String toString() {
        if (value.length() <= 30) {
            return getClass().getSimpleName() + "[***masked***]";
        }
        String prefix = value.substring(0, 17); // "Bearer " + 10 chars
        String suffix = value.substring(value.length() - 10);
        return getClass().getSimpleName() + "[" + prefix + "..." + suffix + "]";
    }

    /**
     * 두 Token이 동일한 값을 가지는지 비교
     *
     * @param o 비교할 객체
     * @return 같은 토큰 값을 가지면 true, 아니면 false
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Token)) return false;
        Token token = (Token) o;
        return Objects.equals(value, token.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}