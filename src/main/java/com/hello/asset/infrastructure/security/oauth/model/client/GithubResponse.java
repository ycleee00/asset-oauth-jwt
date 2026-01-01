package com.hello.asset.infrastructure.security.oauth.model.client;

import com.hello.asset.infrastructure.security.oauth.model.OAuth2Response;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

public class GithubResponse implements OAuth2Response {

    private final Map<String, Object> attribute;

    /**
     * GitHub OAuth2 응답 객체 생성
     *
     * @param attribute GitHub OAuth2 응답 속성 맵
     * @throws IllegalArgumentException attribute가 null인 경우
     */
    public GithubResponse(Map<String, Object> attribute) {
        if (attribute == null) {
            throw new IllegalArgumentException("Attribute map cannot be null");
        }

        this.attribute = Collections.unmodifiableMap(attribute);
    }

    @Override
    public String getProvider() {
        return "github";
    }

    @Override
    public String getProviderId() {
        return Optional.ofNullable(attribute.get("id"))
                .map(Object::toString)
                .orElseThrow(() -> new IllegalStateException("GitHub OAuth2 response missing required field: id"));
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
