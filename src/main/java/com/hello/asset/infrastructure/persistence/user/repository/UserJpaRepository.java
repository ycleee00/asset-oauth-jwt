package com.hello.asset.infrastructure.persistence.user.repository;

import com.hello.asset.domain.user.model.vo.Eno;
import com.hello.asset.domain.user.model.vo.SubjectId;
import com.hello.asset.infrastructure.persistence.user.UserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserJpaRepository extends JpaRepository<UserJpaEntity, Long> {

    /**
     * OAuth2 Provider의 subject 식별자로 사용자를 조회
     *
     * @param subjectId OAuth2 Provider에서 발급한 사용자 subject 식별자
     * @return 조회된 UserJpaEntity를 담은 Optional 객체
     */
    Optional<UserJpaEntity> findBySubjectId(SubjectId subjectId);

    /**
     * 사용자 고유번호(eno)로 사용자를 조회
     *
     * @param eno 사용자 고유번호 (12자리)
     * @return 조회된 UserJpaEntity를 담은 Optional 객체
     */
    Optional<UserJpaEntity> findByEno(Eno eno);
}