package com.hello.asset.domain.user.model;

import lombok.Getter;

@Getter
public enum RoleType {
    ROLE_ADMIN("ROLE_ADMIN"),
    ROLE_OPERATOR("ROLE_OPERATOR"),
    ROLE_USER("ROLE_USER");

    private final String name;

    RoleType(String name) {
        this.name = name;
    }

    /**
     * 문자열 값으로부터 RoleType 열거형을 생성
     * 입력된 문자열을 대문자로 변환한 후 매칭되는 열거형 값을 반환
     *
     * @param value 역할 타입 문자열 (대소문자 무관)
     * @return 매칭되는 RoleType 열거형
     * @throws IllegalArgumentException value가 null이거나 유효하지 않은 경우
     */
    public static RoleType of(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Role type value cannot be null");
        }

        return RoleType.valueOf(value.toUpperCase());
    }
}
