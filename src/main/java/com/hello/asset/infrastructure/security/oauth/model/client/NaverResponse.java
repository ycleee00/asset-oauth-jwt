package com.hello.asset.infrastructure.security.oauth.model.client;

import com.hello.asset.infrastructure.security.oauth.model.OAuth2Response;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

public class NaverResponse implements OAuth2Response {

    private final Map<String, Object> attribute;

    /**
     * Naver OAuth2 응답 객체 생성
     * response 필드에서 실제 사용자 정보 추출
     *
     * @param attribute Naver OAuth2 응답 속성 맵
     * @throws IllegalArgumentException attribute가 null인 경우
     * @throws IllegalStateException    response 필드가 없거나 유효하지 않은 경우
     */
    @SuppressWarnings("unchecked")
    public NaverResponse(Map<String, Object> attribute) {
        if (attribute == null) {
            throw new IllegalArgumentException("Attribute map cannot be null");
        }

        this.attribute = Optional.ofNullable(attribute.get("response"))
                .filter(Map.class::isInstance)
                .map(obj -> (Map<String, Object>) obj)
                .map(Collections::unmodifiableMap)
                .orElseThrow(() -> new IllegalStateException("Naver OAuth2 response missing or invalid field: response"));
    }

    @Override
    public String getProvider() {
        return "naver";
    }

    @Override
    public String getProviderId() {
        return Optional.ofNullable(attribute.get("id"))
                .map(Object::toString)
                .orElseThrow(() -> new IllegalStateException("Naver OAuth2 response missing required field: id"));
    }

    @Override
    public String getEmail() {
        return Optional.ofNullable(attribute.get("email"))
                .map(Object::toString)
                .orElse("");
    }

    @Override
    public String getName() {
        return Optional.ofNullable(attribute.get("name"))
                .map(Object::toString)
                .orElse("");
    }
}
