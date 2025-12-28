package com.hello.asset.domain.user.dto;

import com.hello.asset.domain.user.model.RoleType;
import com.hello.asset.domain.user.model.UserEntity;
import com.hello.asset.global.oauth.dto.OAuth2UserDto;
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
     * UserEntity로부터 UserCacheDto를 생성
     *
     * @param entity 변환할 UserEntity 객체
     * @return 생성된 UserCacheDto 객체
     */
    public static UserCacheDto from(UserEntity entity) {
        return UserCacheDto.builder()
                .idx(entity.getIdx())
                .subjectId(entity.getSubjectId())
                .name(entity.getName())
                .roles(entity.getRoles())
                .email(entity.getEmail())
                .eno(entity.getEno())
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
