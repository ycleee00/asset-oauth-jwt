package com.hello.asset.domain.user.model.vo;

import com.hello.asset.domain.user.model.SocialType;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public class SubjectId {

    private static final String DELIMITER = "::";

    private final SocialType provider;
    private final String providerId;

    /**
     * SubjectId 값 객체를 생성
     *
     * @param provider   OAuth2 Provider 타입
     * @param providerId OAuth2 Provider에서 발급한 사용자 고유 ID
     * @throws IllegalArgumentException provider 또는 providerId가 null이거나 비어있는 경우
     */
    private SubjectId(SocialType provider, String providerId) {
        validate(provider, providerId);
        this.provider = provider;
        this.providerId = providerId;
    }

    /**
     * provider와 providerId로부터 SubjectId 값 객체를 생성
     *
     * @param provider   OAuth2 Provider 타입
     * @param providerId OAuth2 Provider에서 발급한 사용자 고유 ID
     * @return SubjectId 값 객체
     * @throws IllegalArgumentException provider 또는 providerId가 null이거나 비어있는 경우
     */
    public static SubjectId of(SocialType provider, String providerId) {
        return new SubjectId(provider, providerId);
    }

    /**
     * 문자열로부터 SubjectId 값 객체를 파싱
     * 입력 형식: "{provider}::{providerId}"
     *
     * @param raw "{provider}::{providerId}" 형식의 문자열
     * @return SubjectId 값 객체
     * @throws IllegalArgumentException raw가 null이거나 형식이 올바르지 않은 경우
     */
    public static SubjectId from(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("SubjectId raw value cannot be null");
        }

        String[] parts = raw.split(DELIMITER);
        if (parts.length != 2) {
            throw new IllegalArgumentException(
                String.format("SubjectId must be in format '{provider}::{providerId}', but was '%s'", raw)
            );
        }

        SocialType provider = SocialType.of(parts[0]);
        String providerId = parts[1];

        return new SubjectId(provider, providerId);
    }

    /**
     * SubjectId 구성 요소의 유효성을 검증
     *
     * @param provider   OAuth2 Provider 타입
     * @param providerId OAuth2 Provider에서 발급한 사용자 고유 ID
     * @throws IllegalArgumentException provider 또는 providerId가 null이거나 비어있는 경우
     */
    private void validate(SocialType provider, String providerId) {
        if (provider == null) {
            throw new IllegalArgumentException("SubjectId provider cannot be null");
        }

        if (providerId == null || providerId.isBlank()) {
            throw new IllegalArgumentException("SubjectId providerId cannot be null or blank");
        }
    }

    /**
     * SubjectId를 "{provider}::{providerId}" 형식의 문자열로 반환
     *
     * @return "{provider}::{providerId}" 형식의 문자열
     */
    public String getValue() {
        return provider.name().toLowerCase() + DELIMITER + providerId;
    }

    /**
     * SubjectId를 "{provider}::{providerId}" 형식의 문자열로 반환
     *
     * @return "{provider}::{providerId}" 형식의 문자열
     */
    @Override
    public String toString() {
        return getValue();
    }
}