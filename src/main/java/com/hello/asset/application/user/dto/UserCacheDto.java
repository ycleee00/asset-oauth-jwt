package com.hello.asset.application.user.dto;

import com.hello.asset.domain.user.model.RoleType;
import com.hello.asset.domain.user.model.User;
import com.hello.asset.infrastructure.security.jwt.dto.OAuth2UserDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCacheDto implements Serializable {

    private static final long serialVersionUID = 450923295481L;

    private Long idx;
    private String subjectId;
    private String name;
    private List<RoleType> roles;
    private String email;
    private String eno;

    /**
     * User로부터 UserCacheDto를 생성
     *
     * @param user 변환할 User 객체
     * @return 생성된 UserCacheDto 객체
     */
    public static UserCacheDto from(User user) {
        return UserCacheDto.builder()
                .idx(user.getIdx())
                .subjectId(user.getSubjectId().getValue())
                .name(user.getName())
                .roles(user.getRoles())
                .email(user.getEmail())
                .eno(user.getEno().getValue())
                .build();
    }

    /**
     * UserCacheDto를 OAuth2UserDto로 변환
     *
     * @param dto 변환할 UserCacheDto 객체
     * @return 생성된 OAuth2UserDto 객체
     */
    public static OAuth2UserDto toDto(UserCacheDto dto) {
        return OAuth2UserDto.builder()
                .idx(dto.getIdx())
                .subjectId(dto.getSubjectId())
                .name(dto.getName())
                .roles(dto.getRoles())
                .email(dto.getEmail())
                .eno(dto.getEno())
                .build();
    }
}
