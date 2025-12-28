package com.hello.asset.global.oauth.model;

public interface OAuth2Response {
    /**
     * OAuth2 Provider 이름 반환
     *
     * @return Provider 이름 (예: "github", "google")
     */
    String getProvider();

    /**
     * OAuth2 Provider가 발급한 사용자 고유 ID 반환
     *
     * @return Provider의 사용자 ID
     */
    String getProviderId();

    /**
     * 사용자 이메일 반환
     *
     * @return 사용자 이메일
     */
    String getEmail();

    /**
     * 사용자 이름 반환
     *
     * @return 사용자 이름
     */
    String getName();

    /**
     * Provider와 ProviderId를 결합한 고유 Subject 반환
     * 형식: "provider::providerId"
     *
     * @return 고유 Subject 문자열
     */
    default String getSubject() {
        return getProvider() + "::" + getProviderId();
    }
}
