package com.hello.asset.global.oauth.model;

import lombok.Getter;

@Getter
public enum SocialType {
    GITHUB("GITHUB"),
    GOOGLE("GOOGLE"),
    KAKAO("KAKAO"),
    NAVER("NAVER");

    private final String name;

    SocialType(String name) {
        this.name = name;
    }

    /**
     * 문자열 값으로부터 SocialType 열거형을 생성
     * 입력된 문자열을 대문자로 변환한 후 매칭되는 열거형 값을 반환
     *
     * @param value 소셜 타입 문자열 (대소문자 무관)
     * @return 매칭되는 SocialType 열거형
     * @throws IllegalArgumentException value가 null이거나 유효하지 않은 경우
     */
    public static SocialType of(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Social type value cannot be null");
        }

        return SocialType.valueOf(value.toUpperCase());
    }
}
