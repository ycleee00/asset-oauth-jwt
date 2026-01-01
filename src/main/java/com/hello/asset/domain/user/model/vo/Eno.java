package com.hello.asset.domain.user.model.vo;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public class Eno {

    private static final int ENO_LENGTH = 12;
    private static final String VALID_PATTERN = "^[0-9A-Za-z]{12}$";

    private final String value;

    /**
     * Eno 값 객체를 생성
     *
     * @param value 12자리 영숫자 문자열
     * @throws IllegalArgumentException value가 null이거나 형식이 올바르지 않은 경우
     */
    private Eno(String value) {
        validate(value);
        this.value = value;
    }

    /**
     * 문자열로부터 Eno 값 객체를 생성
     *
     * @param value 12자리 영숫자 문자열
     * @return Eno 값 객체
     * @throws IllegalArgumentException value가 null이거나 형식이 올바르지 않은 경우
     */
    public static Eno of(String value) {
        return new Eno(value);
    }

    /**
     * Eno 값의 유효성을 검증
     *
     * @param value 검증할 값
     * @throws IllegalArgumentException value가 null이거나 형식이 올바르지 않은 경우
     */
    private void validate(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Eno value cannot be null");
        }

        if (value.length() != ENO_LENGTH) {
            throw new IllegalArgumentException(
                String.format("Eno must be exactly %d characters long, but was %d", ENO_LENGTH, value.length())
            );
        }

        if (!value.matches(VALID_PATTERN)) {
            throw new IllegalArgumentException(
                "Eno must contain only alphanumeric characters (0-9, A-Z, a-z)"
            );
        }
    }

    /**
     * Eno 값을 문자열로 반환
     *
     * @return 12자리 영숫자 문자열
     */
    @Override
    public String toString() {
        return value;
    }
}