package com.hello.asset.global.oauth.dto;

import com.hello.asset.domain.user.model.RoleType;
import com.hello.asset.domain.user.model.UserEntity;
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
     * UserEntity로부터 OAuth2UserDto를 생성
     *
     * @param userEntity 변환할 UserEntity 객체
     * @return 생성된 OAuth2UserDto 객체
     */
    public static OAuth2UserDto of(UserEntity userEntity) {
        return OAuth2UserDto.builder()
                .idx(userEntity.getIdx())
                .subjectId(userEntity.getSubjectId())
                .name(userEntity.getName())
                .roles(userEntity.getRoles())
                .email(userEntity.getEmail())
                .eno(userEntity.getEno())
                .build();
    }
}
