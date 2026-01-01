package com.hello.asset.infrastructure.security.oauth.model;

import com.hello.asset.infrastructure.security.jwt.dto.OAuth2UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class CustomOAuth2User implements OAuth2User {

    private final OAuth2UserDto oAuth2UserDto;

    /**
     * OAuth2 사용자 속성 반환
     *
     * @return null
     */
    @Override
    public Map<String, Object> getAttributes() {
        return null;
    }

    /**
     * 사용자의 권한 목록을 GrantedAuthority로 변환하여 반환
     *
     * @return 사용자 권한 목록
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return oAuth2UserDto.getRoles().stream()
                .map(role -> (GrantedAuthority) role::getName)
                .collect(Collectors.toList());
    }

    /**
     * 사용자 이름 반환 (eno 사용)
     * Spring Security의 Principal 이름으로 사용
     *
     * @return 사용자 고유번호 (eno)
     */
    @Override
    public String getName() {
        return oAuth2UserDto.getEno();
    }

    /**
     * OAuth2 Provider의 Subject ID 반환
     *
     * @return Subject ID
     */
    public String getSubjectId() {
        return oAuth2UserDto.getSubjectId();
    }
}
