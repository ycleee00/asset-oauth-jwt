package com.hello.asset.domain.user.model;

import com.hello.asset.domain.user.convert.RoleTypeConverter;
import com.hello.asset.global.common.audit.model.BaseEntity;
import com.hello.asset.global.oauth.model.OAuth2Response;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "asset_user")
public class UserEntity extends BaseEntity {

    @Id
    @Comment("사용자 PK")
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    private Long idx;

    @Comment("OAuth2 Provider에서 발급한 사용자 subject 식별자")
    @Column(name = "subject_id", updatable = false, nullable = false, unique = true)
    private String subjectId;

    @Comment("사용자 이름 (OAuth2 Provider 기준)")
    @Column(name = "name", nullable = false)
    private String name;

    @Convert(converter = RoleTypeConverter.class)
    @Comment("사용자 역할 목록 (다중 권한)")
    @Column(name = "role", nullable = false)
    private List<RoleType> roles = new ArrayList<>();

    @Comment("사용자 이메일 (OAuth2 Provider 기준)")
    @Column(name = "email", nullable = false)
    private String email;

    @Comment("사용자 고유번호")
    @Column(name = "eno", updatable = false, nullable = false, unique = true, columnDefinition = "varchar(12)")
    private String eno;

    @Builder
    public UserEntity(String subjectId, String name, String email, String eno) {
        this.subjectId = subjectId;
        this.name = name;
        this.email = email;
        this.eno = eno;
    }

    /**
     * 사용자에게 역할을 추가
     * 이미 해당 역할을 가지고 있는 경우 중복 추가되지 않음
     *
     * @param role 추가할 역할
     */
    public void addUserRole(RoleType role) {
        if (!this.roles.contains(role)) {
            this.roles.add(role);
        }
    }

    /**
     * 사용자로부터 역할을 제거
     *
     * @param role 제거할 역할
     */
    public void removeUserRole(RoleType role) {
        this.roles.remove(role);
    }

    /**
     * OAuth2 응답 정보로부터 UserEntity를 생성
     *
     * @param subjectId       OAuth2 Provider에서 발급한 사용자 subject 식별자
     * @param eno             사용자 고유번호
     * @param oAuth2Response  OAuth2 인증 응답 객체
     * @return 생성된 UserEntity 객체
     */
    public static UserEntity from(String subjectId, String eno, OAuth2Response oAuth2Response) {
        return UserEntity.builder()
                .subjectId(subjectId)
                .name(oAuth2Response.getName())
                .email(oAuth2Response.getEmail())
                .eno(eno)
                .build();
    }
}
