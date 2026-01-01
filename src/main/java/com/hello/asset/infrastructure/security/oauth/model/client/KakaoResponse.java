package com.hello.asset.infrastructure.security.oauth.model.client;

import com.hello.asset.infrastructure.security.oauth.model.OAuth2Response;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

public class KakaoResponse implements OAuth2Response {

    private final Map<String, Object> attribute;
    private final Map<String, Object> account;
    private final Map<String, Object> profile;

    /**
     * Kakao OAuth2 응답 객체 생성
     * kakao_account와 profile 중첩 구조를 파싱
     *
     * @param attribute Kakao OAuth2 응답 속성 맵
     * @throws IllegalArgumentException attribute가 null인 경우
     */
    @SuppressWarnings("unchecked")
    public KakaoResponse(Map<String, Object> attribute) {
        if (attribute == null) {
            throw new IllegalArgumentException("Attribute map cannot be null");
        }

        this.attribute = Collections.unmodifiableMap(attribute);
        this.account = Optional.ofNullable(attribute.get("kakao_account"))
                .filter(Map.class::isInstance)
                .map(obj -> (Map<String, Object>) obj)
                .map(Collections::unmodifiableMap)
                .orElse(Collections.emptyMap());
        this.profile = Optional.ofNullable(this.account.get("profile"))
                .filter(Map.class::isInstance)
                .map(obj -> (Map<String, Object>) obj)
                .map(Collections::unmodifiableMap)
                .orElse(Collections.emptyMap());
    }

    @Override
    public String getProvider() {
        return "kakao";
    }

    @Override
    public String getProviderId() {
        return Optional.ofNullable(attribute.get("id"))
                .map(Object::toString)
                .orElseThrow(() -> new IllegalStateException("Kakao OAuth2 response missing required field: id"));
    }

    @Override
    public String getEmail() {
        return Optional.ofNullable(account.get("email"))
                .map(Object::toString)
                .orElse("");
    }

    @Override
    public String getName() {
        return Optional.ofNullable(profile.get("nickname"))
                .map(Object::toString)
                .orElse("");
    }
}
