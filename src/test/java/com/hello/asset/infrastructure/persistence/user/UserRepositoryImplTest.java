package com.hello.asset.infrastructure.persistence.user;

import com.hello.asset.domain.user.model.RoleType;
import com.hello.asset.domain.user.model.User;
import com.hello.asset.domain.user.model.vo.Eno;
import com.hello.asset.domain.user.model.vo.SubjectId;
import com.hello.asset.domain.user.repository.UserRepository;
import com.hello.asset.infrastructure.persistence.user.repository.UserRepositoryImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({UserRepositoryImpl.class, UserMapper.class})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@DisplayName("UserRepositoryImpl 통합 테스트")
class UserRepositoryImplTest {

    @Autowired
    private UserRepository userRepository;

    private static final String TEST_ENO = "abc123def456";
    private static final String TEST_SUBJECT_ID = "github::12345";
    private static final String TEST_NAME = "testuser";
    private static final String TEST_EMAIL = "test@example.com";

    @Test
    @DisplayName("User를 저장하고 조회할 수 있다")
    void save_shouldPersistUser() {
        // given
        User user = User.create(
                SubjectId.from(TEST_SUBJECT_ID),
                TEST_NAME,
                TEST_EMAIL,
                Eno.of(TEST_ENO)
        );
        user.addUserRole(RoleType.ROLE_USER);

        // when
        User saved = userRepository.save(user);

        // then
        assertThat(saved).isNotNull();
        assertThat(saved.getIdx()).isNotNull();
        assertThat(saved.getEno()).isEqualTo(Eno.of(TEST_ENO));
        assertThat(saved.getSubjectId()).isEqualTo(SubjectId.from(TEST_SUBJECT_ID));
        assertThat(saved.getName()).isEqualTo(TEST_NAME);
        assertThat(saved.getEmail()).isEqualTo(TEST_EMAIL);
        assertThat(saved.getRoles()).containsExactly(RoleType.ROLE_USER);
    }

    @Test
    @DisplayName("Eno로 User를 조회할 수 있다")
    void findByEno_shouldReturnUser() {
        // given
        User user = User.create(
                SubjectId.from(TEST_SUBJECT_ID),
                TEST_NAME,
                TEST_EMAIL,
                Eno.of(TEST_ENO)
        );
        user.addUserRole(RoleType.ROLE_ADMIN);
        userRepository.save(user);

        // when
        Optional<User> found = userRepository.findByEno(Eno.of(TEST_ENO));

        // then
        assertThat(found).isPresent();
        assertThat(found.get().getEno()).isEqualTo(Eno.of(TEST_ENO));
        assertThat(found.get().getRoles()).containsExactly(RoleType.ROLE_ADMIN);
    }

    @Test
    @DisplayName("존재하지 않는 Eno로 조회하면 빈 Optional을 반환한다")
    void findByEno_shouldReturnEmptyWhenNotFound() {
        // when
        Optional<User> found = userRepository.findByEno(Eno.of("zzzZZZ999999"));

        // then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("SubjectId로 User를 조회할 수 있다")
    void findBySubjectId_shouldReturnUser() {
        // given
        User user = User.create(
                SubjectId.from(TEST_SUBJECT_ID),
                TEST_NAME,
                TEST_EMAIL,
                Eno.of(TEST_ENO)
        );
        user.addUserRole(RoleType.ROLE_OPERATOR);
        userRepository.save(user);

        // when
        Optional<User> found = userRepository.findBySubjectId(SubjectId.from(TEST_SUBJECT_ID));

        // then
        assertThat(found).isPresent();
        assertThat(found.get().getSubjectId()).isEqualTo(SubjectId.from(TEST_SUBJECT_ID));
        assertThat(found.get().getRoles()).containsExactly(RoleType.ROLE_OPERATOR);
    }

    @Test
    @DisplayName("존재하지 않는 SubjectId로 조회하면 빈 Optional을 반환한다")
    void findBySubjectId_shouldReturnEmptyWhenNotFound() {
        // when
        Optional<User> found = userRepository.findBySubjectId(SubjectId.from("github::999999"));

        // then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("저장된 User를 수정할 수 있다")
    void save_shouldUpdateExistingUser() {
        // given
        User user = User.create(
                SubjectId.from(TEST_SUBJECT_ID),
                TEST_NAME,
                TEST_EMAIL,
                Eno.of(TEST_ENO)
        );
        user.addUserRole(RoleType.ROLE_USER);
        User saved = userRepository.save(user);

        // when - 역할 추가
        saved.addUserRole(RoleType.ROLE_ADMIN);
        User updated = userRepository.save(saved);

        // then
        assertThat(updated.getIdx()).isEqualTo(saved.getIdx());
        assertThat(updated.getRoles()).containsExactlyInAnyOrder(RoleType.ROLE_USER, RoleType.ROLE_ADMIN);

        // verify - DB에서 다시 조회
        User found = userRepository.findByEno(Eno.of(TEST_ENO)).orElseThrow();
        assertThat(found.getRoles()).containsExactlyInAnyOrder(RoleType.ROLE_USER, RoleType.ROLE_ADMIN);
    }

    @Test
    @DisplayName("User를 삭제할 수 있다")
    void delete_shouldRemoveUser() {
        // given
        User user = User.create(
                SubjectId.from(TEST_SUBJECT_ID),
                TEST_NAME,
                TEST_EMAIL,
                Eno.of(TEST_ENO)
        );
        user.addUserRole(RoleType.ROLE_USER);
        User saved = userRepository.save(user);

        // when
        userRepository.delete(saved);

        // then
        Optional<User> found = userRepository.findByEno(Eno.of(TEST_ENO));
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("idx가 null인 User를 삭제하면 예외가 발생하지 않는다")
    void delete_shouldDoNothingWhenIdxIsNull() {
        // given
        User user = User.create(
                SubjectId.from(TEST_SUBJECT_ID),
                TEST_NAME,
                TEST_EMAIL,
                Eno.of(TEST_ENO)
        );

        // when & then - 예외가 발생하지 않아야 함
        userRepository.delete(user);
    }

    @Test
    @DisplayName("존재하지 않는 idx로 업데이트하면 예외가 발생한다")
    void save_shouldThrowExceptionWhenIdxNotFound() {
        // given
        User user = User.builder()
                .idx(999999L)
                .subjectId(SubjectId.from(TEST_SUBJECT_ID))
                .name(TEST_NAME)
                .email(TEST_EMAIL)
                .eno(Eno.of(TEST_ENO))
                .build();

        // when & then
        assertThatThrownBy(() -> userRepository.save(user))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("User not found with idx");
    }

    @Test
    @DisplayName("User 저장 시 도메인 모델로 반환된다")
    void save_shouldReturnDomainModel() {
        // given
        User user = User.create(
                SubjectId.from(TEST_SUBJECT_ID),
                TEST_NAME,
                TEST_EMAIL,
                Eno.of(TEST_ENO)
        );
        user.addUserRole(RoleType.ROLE_USER);

        // when
        User saved = userRepository.save(user);

        // then
        assertThat(saved).isInstanceOf(User.class);
        assertThat(saved).isNotInstanceOf(UserJpaEntity.class);
    }

    @Test
    @DisplayName("User 조회 시 도메인 모델로 반환된다")
    void findByEno_shouldReturnDomainModel() {
        // given
        User user = User.create(
                SubjectId.from(TEST_SUBJECT_ID),
                TEST_NAME,
                TEST_EMAIL,
                Eno.of(TEST_ENO)
        );
        user.addUserRole(RoleType.ROLE_USER);
        userRepository.save(user);

        // when
        User found = userRepository.findByEno(Eno.of(TEST_ENO)).orElseThrow();

        // then
        assertThat(found).isInstanceOf(User.class);
        assertThat(found).isNotInstanceOf(UserJpaEntity.class);
    }

    @Test
    @DisplayName("역할 변경 후 저장하면 변경사항이 반영된다")
    void save_shouldPersistRoleChanges() {
        // given
        User user = User.create(
                SubjectId.from(TEST_SUBJECT_ID),
                TEST_NAME,
                TEST_EMAIL,
                Eno.of(TEST_ENO)
        );
        user.addUserRole(RoleType.ROLE_USER);
        user.addUserRole(RoleType.ROLE_ADMIN);
        user.addUserRole(RoleType.ROLE_OPERATOR);
        User saved = userRepository.save(user);

        // when - 역할 제거
        saved.removeUserRole(RoleType.ROLE_ADMIN);
        userRepository.save(saved);

        // then
        User found = userRepository.findByEno(Eno.of(TEST_ENO)).orElseThrow();
        assertThat(found.getRoles()).containsExactlyInAnyOrder(RoleType.ROLE_USER, RoleType.ROLE_OPERATOR);
        assertThat(found.getRoles()).doesNotContain(RoleType.ROLE_ADMIN);
    }
}