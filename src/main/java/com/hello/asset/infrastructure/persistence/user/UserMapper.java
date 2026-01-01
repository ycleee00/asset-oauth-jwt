package com.hello.asset.infrastructure.persistence.user;

import com.hello.asset.domain.user.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    /**
     * UserJpaEntity를 User 도메인 모델로 변환
     *
     * @param jpaEntity JPA 엔티티
     * @return User 도메인 모델
     */
    public User toDomain(UserJpaEntity jpaEntity) {
        if (jpaEntity == null) {
            return null;
        }

        return User.builder()
                .idx(jpaEntity.getIdx())
                .subjectId(jpaEntity.getSubjectId())
                .name(jpaEntity.getName())
                .roles(jpaEntity.getRoles())
                .email(jpaEntity.getEmail())
                .eno(jpaEntity.getEno())
                .createdEno(jpaEntity.getCreatedEno())
                .modifiedEno(jpaEntity.getModifiedEno())
                .createdDate(jpaEntity.getCreatedDate())
                .modifiedDate(jpaEntity.getModifiedDate())
                .build();
    }

    /**
     * User 도메인 모델을 UserJpaEntity로 변환
     *
     * @param user User 도메인 모델
     * @return JPA 엔티티
     */
    public UserJpaEntity toJpaEntity(User user) {
        if (user == null) {
            return null;
        }

        UserJpaEntity jpaEntity = UserJpaEntity.builder()
                .idx(user.getIdx())
                .subjectId(user.getSubjectId())
                .name(user.getName())
                .roles(user.getRoles())
                .email(user.getEmail())
                .eno(user.getEno())
                .build();

        jpaEntity.setDomainEvents(user.getDomainEvents());

        return jpaEntity;
    }

    /**
     * User 도메인 모델의 변경사항을 기존 UserJpaEntity에 반영
     *
     * @param user      User 도메인 모델
     * @param jpaEntity 업데이트할 JPA 엔티티
     */
    public void updateJpaEntity(User user, UserJpaEntity jpaEntity) {
        if (user == null || jpaEntity == null) {
            return;
        }

        jpaEntity.updateRoles(user.getRoles());

        jpaEntity.setDomainEvents(user.getDomainEvents());
    }
}