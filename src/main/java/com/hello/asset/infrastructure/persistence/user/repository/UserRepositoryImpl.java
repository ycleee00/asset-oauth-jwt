package com.hello.asset.infrastructure.persistence.user.repository;

import com.hello.asset.domain.user.model.User;
import com.hello.asset.domain.user.model.vo.Eno;
import com.hello.asset.domain.user.model.vo.SubjectId;
import com.hello.asset.domain.user.repository.UserRepository;
import com.hello.asset.infrastructure.persistence.user.UserJpaEntity;
import com.hello.asset.infrastructure.persistence.user.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserJpaRepository userJpaRepository;
    private final UserMapper userMapper;

    /**
     * OAuth2 Provider의 subject 식별자로 사용자를 조회
     * JPA 엔티티를 도메인 모델로 변환하여 반환
     *
     * @param subjectId OAuth2 Provider에서 발급한 사용자 subject 식별자
     * @return 조회된 User 도메인 모델을 담은 Optional 객체
     */
    @Override
    public Optional<User> findBySubjectId(SubjectId subjectId) {
        return userJpaRepository.findBySubjectId(subjectId)
                .map(userMapper::toDomain);
    }

    /**
     * 사용자 고유번호(eno)로 사용자를 조회
     * JPA 엔티티를 도메인 모델로 변환하여 반환
     *
     * @param eno 사용자 고유번호 (12자리)
     * @return 조회된 User 도메인 모델을 담은 Optional 객체
     */
    @Override
    public Optional<User> findByEno(Eno eno) {
        return userJpaRepository.findByEno(eno)
                .map(userMapper::toDomain);
    }

    /**
     * 사용자를 저장하거나 업데이트
     * idx가 있으면 기존 엔티티를 업데이트하고, 없으면 새로운 엔티티를 생성
     *
     * @param user 저장할 User 도메인 모델
     * @return 저장된 User 도메인 모델
     * @throws IllegalStateException idx가 존재하지만 DB에서 찾을 수 없는 경우
     */
    @Override
    public User save(User user) {
        UserJpaEntity jpaEntity;

        if (user.getIdx() != null) {
            jpaEntity = userJpaRepository.findById(user.getIdx())
                    .orElseThrow(() -> new IllegalStateException("User not found with idx: " + user.getIdx()));

            userMapper.updateJpaEntity(user, jpaEntity);
        } else {
            jpaEntity = userMapper.toJpaEntity(user);
        }

        UserJpaEntity savedEntity = userJpaRepository.save(jpaEntity);
        return userMapper.toDomain(savedEntity);
    }

    /**
     * 사용자를 삭제
     * idx가 있는 경우에만 삭제 수행
     *
     * @param user 삭제할 User 도메인 모델
     */
    @Override
    public void delete(User user) {
        if (user.getIdx() != null) {
            userJpaRepository.deleteById(user.getIdx());
        }
    }
}