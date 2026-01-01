package com.hello.asset.infrastructure.security.jwt.dto;

import com.hello.asset.domain.user.model.RoleType;
import com.hello.asset.domain.user.model.User;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor
public class OAuth2UserDto {

    private Long idx;
    private String subjectId;
    private String name;
    private List<RoleType> roles = new ArrayList<>();
    private String email;
    private String eno;

    @Builder
    public OAuth2UserDto(Long idx, String subjectId, String name, List<RoleType> roles, String email, String eno) {
        this.idx = idx;
        this.subjectId = subjectId;
        this.name = name;
        this.roles = roles;
        this.email = email;
        this.eno = eno;
    }

    /**
     * User로부터 OAuth2UserDto를 생성
     *
     * @param user 변환할 User 객체
     * @return 생성된 OAuth2UserDto 객체
     */
    public static OAuth2UserDto of(User user) {
        return OAuth2UserDto.builder()
                .idx(user.getIdx())
                .subjectId(user.getSubjectId().getValue())
                .name(user.getName())
                .roles(user.getRoles())
                .email(user.getEmail())
                .eno(user.getEno().getValue())
                .build();
    }
}
