package com.hello.asset.domain.user.repository;

import com.hello.asset.domain.user.model.User;
import com.hello.asset.domain.user.model.vo.Eno;
import com.hello.asset.domain.user.model.vo.SubjectId;

import java.util.Optional;

public interface UserRepository {

    /**
     * OAuth2 Provider의 subject 식별자로 사용자를 조회
     *
     * @param subjectId OAuth2 Provider에서 발급한 사용자 subject 식별자
     * @return 조회된 User를 담은 Optional 객체
     */
    Optional<User> findBySubjectId(SubjectId subjectId);

    /**
     * 사용자 고유번호(eno)로 사용자를 조회
     *
     * @param eno 사용자 고유번호 (12자리)
     * @return 조회된 User를 담은 Optional 객체
     */
    Optional<User> findByEno(Eno eno);

    /**
     * 사용자를 저장
     *
     * @param user 저장할 User
     * @return 저장된 User
     */
    User save(User user);

    /**
     * 사용자를 삭제
     *
     * @param user 삭제할 User
     */
    void delete(User user);
}
