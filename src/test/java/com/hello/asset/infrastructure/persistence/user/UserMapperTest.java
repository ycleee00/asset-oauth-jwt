package com.hello.asset.infrastructure.persistence.user;

import com.hello.asset.domain.user.model.RoleType;
import com.hello.asset.domain.user.model.User;
import com.hello.asset.domain.user.model.vo.Eno;
import com.hello.asset.domain.user.model.vo.SubjectId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("UserMapper 단위 테스트")
class UserMapperTest {

    private final UserMapper userMapper = new UserMapper();

    private static final String TEST_ENO = "abc123def456";
    private static final String TEST_SUBJECT_ID = "github::12345";
    private static final String TEST_NAME = "testuser";
    private static final String TEST_EMAIL = "test@example.com";

    @Test
    @DisplayName("UserJpaEntity를 User 도메인 모델로 변환할 수 있다")
    void toDomain_shouldConvertJpaEntityToDomain() {
        // given
        List<RoleType> roles = Arrays.asList(RoleType.ROLE_USER, RoleType.ROLE_ADMIN);
        UserJpaEntity jpaEntity = UserJpaEntity.builder()
                .idx(1L)
                .subjectId(SubjectId.from(TEST_SUBJECT_ID))
                .name(TEST_NAME)
                .roles(roles)
                .email(TEST_EMAIL)
                .eno(Eno.of(TEST_ENO))
                .build();

        // when
        User user = userMapper.toDomain(jpaEntity);

        // then
        assertThat(user).isNotNull();
        assertThat(user.getIdx()).isEqualTo(1L);
        assertThat(user.getSubjectId()).isEqualTo(SubjectId.from(TEST_SUBJECT_ID));
        assertThat(user.getName()).isEqualTo(TEST_NAME);
        assertThat(user.getRoles()).containsExactlyInAnyOrder(RoleType.ROLE_USER, RoleType.ROLE_ADMIN);
        assertThat(user.getEmail()).isEqualTo(TEST_EMAIL);
        assertThat(user.getEno()).isEqualTo(Eno.of(TEST_ENO));
    }

    @Test
    @DisplayName("null JpaEntity를 변환하면 null을 반환한다")
    void toDomain_shouldReturnNullWhenJpaEntityIsNull() {
        // when
        User user = userMapper.toDomain(null);

        // then
        assertThat(user).isNull();
    }

    @Test
    @DisplayName("User 도메인 모델을 UserJpaEntity로 변환할 수 있다")
    void toJpaEntity_shouldConvertDomainToJpaEntity() {
        // given
        List<RoleType> roles = Arrays.asList(RoleType.ROLE_OPERATOR);
        User user = User.builder()
                .idx(2L)
                .subjectId(SubjectId.from(TEST_SUBJECT_ID))
                .name(TEST_NAME)
                .roles(roles)
                .email(TEST_EMAIL)
                .eno(Eno.of(TEST_ENO))
                .build();

        // when
        UserJpaEntity jpaEntity = userMapper.toJpaEntity(user);

        // then
        assertThat(jpaEntity).isNotNull();
        assertThat(jpaEntity.getIdx()).isEqualTo(2L);
        assertThat(jpaEntity.getSubjectId()).isEqualTo(SubjectId.from(TEST_SUBJECT_ID));
        assertThat(jpaEntity.getName()).isEqualTo(TEST_NAME);
        assertThat(jpaEntity.getRoles()).containsExactly(RoleType.ROLE_OPERATOR);
        assertThat(jpaEntity.getEmail()).isEqualTo(TEST_EMAIL);
        assertThat(jpaEntity.getEno()).isEqualTo(Eno.of(TEST_ENO));
    }

    @Test
    @DisplayName("null User를 변환하면 null을 반환한다")
    void toJpaEntity_shouldReturnNullWhenUserIsNull() {
        // when
        UserJpaEntity jpaEntity = userMapper.toJpaEntity(null);

        // then
        assertThat(jpaEntity).isNull();
    }

    @Test
    @DisplayName("도메인 이벤트를 JpaEntity로 복사한다")
    void toJpaEntity_shouldCopyDomainEvents() {
        // given
        User user = User.builder()
                .subjectId(SubjectId.from(TEST_SUBJECT_ID))
                .name(TEST_NAME)
                .email(TEST_EMAIL)
                .eno(Eno.of(TEST_ENO))
                .build();
        user.addUserRole(RoleType.ROLE_USER);

        // when
        UserJpaEntity jpaEntity = userMapper.toJpaEntity(user);

        // then
        assertThat(jpaEntity.getDomainEvents()).hasSize(1);
        assertThat(jpaEntity.getDomainEvents()).isEqualTo(user.getDomainEvents());
    }

    @Test
    @DisplayName("User 도메인 모델의 변경사항을 기존 JpaEntity에 반영할 수 있다")
    void updateJpaEntity_shouldUpdateRoles() {
        // given
        List<RoleType> originalRoles = Arrays.asList(RoleType.ROLE_USER);
        UserJpaEntity jpaEntity = UserJpaEntity.builder()
                .idx(1L)
                .subjectId(SubjectId.from(TEST_SUBJECT_ID))
                .name(TEST_NAME)
                .roles(originalRoles)
                .email(TEST_EMAIL)
                .eno(Eno.of(TEST_ENO))
                .build();

        List<RoleType> updatedRoles = Arrays.asList(RoleType.ROLE_USER, RoleType.ROLE_ADMIN);
        User user = User.builder()
                .idx(1L)
                .subjectId(SubjectId.from(TEST_SUBJECT_ID))
                .name(TEST_NAME)
                .roles(updatedRoles)
                .email(TEST_EMAIL)
                .eno(Eno.of(TEST_ENO))
                .build();

        // when
        userMapper.updateJpaEntity(user, jpaEntity);

        // then
        assertThat(jpaEntity.getRoles()).containsExactlyInAnyOrder(RoleType.ROLE_USER, RoleType.ROLE_ADMIN);
    }

    @Test
    @DisplayName("updateJpaEntity는 도메인 이벤트를 복사한다")
    void updateJpaEntity_shouldCopyDomainEvents() {
        // given
        UserJpaEntity jpaEntity = UserJpaEntity.builder()
                .idx(1L)
                .subjectId(SubjectId.from(TEST_SUBJECT_ID))
                .name(TEST_NAME)
                .roles(Arrays.asList(RoleType.ROLE_USER))
                .email(TEST_EMAIL)
                .eno(Eno.of(TEST_ENO))
                .build();

        User user = User.builder()
                .idx(1L)
                .subjectId(SubjectId.from(TEST_SUBJECT_ID))
                .name(TEST_NAME)
                .roles(Arrays.asList(RoleType.ROLE_USER, RoleType.ROLE_ADMIN))
                .email(TEST_EMAIL)
                .eno(Eno.of(TEST_ENO))
                .build();
        user.addUserRole(RoleType.ROLE_OPERATOR);

        // when
        userMapper.updateJpaEntity(user, jpaEntity);

        // then
        assertThat(jpaEntity.getDomainEvents()).hasSize(1);
    }

    @Test
    @DisplayName("null User로 updateJpaEntity를 호출하면 아무 작업도 수행하지 않는다")
    void updateJpaEntity_shouldDoNothingWhenUserIsNull() {
        // given
        List<RoleType> originalRoles = Arrays.asList(RoleType.ROLE_USER);
        UserJpaEntity jpaEntity = UserJpaEntity.builder()
                .idx(1L)
                .subjectId(SubjectId.from(TEST_SUBJECT_ID))
                .name(TEST_NAME)
                .roles(originalRoles)
                .email(TEST_EMAIL)
                .eno(Eno.of(TEST_ENO))
                .build();

        // when
        userMapper.updateJpaEntity(null, jpaEntity);

        // then
        assertThat(jpaEntity.getRoles()).containsExactly(RoleType.ROLE_USER);
    }

    @Test
    @DisplayName("null JpaEntity로 updateJpaEntity를 호출하면 아무 작업도 수행하지 않는다")
    void updateJpaEntity_shouldDoNothingWhenJpaEntityIsNull() {
        // given
        User user = User.builder()
                .idx(1L)
                .subjectId(SubjectId.from(TEST_SUBJECT_ID))
                .name(TEST_NAME)
                .roles(Arrays.asList(RoleType.ROLE_USER))
                .email(TEST_EMAIL)
                .eno(Eno.of(TEST_ENO))
                .build();

        // when & then - 예외가 발생하지 않아야 함
        userMapper.updateJpaEntity(user, null);
    }

    @Test
    @DisplayName("toDomain 변환 시 roles 목록이 독립적으로 복사된다")
    void toDomain_shouldCreateIndependentRolesList() {
        // given
        List<RoleType> roles = Arrays.asList(RoleType.ROLE_USER);
        UserJpaEntity jpaEntity = UserJpaEntity.builder()
                .idx(1L)
                .subjectId(SubjectId.from(TEST_SUBJECT_ID))
                .name(TEST_NAME)
                .roles(roles)
                .email(TEST_EMAIL)
                .eno(Eno.of(TEST_ENO))
                .build();

        // when
        User user = userMapper.toDomain(jpaEntity);
        user.addUserRole(RoleType.ROLE_ADMIN);

        // then
        assertThat(user.getRoles()).hasSize(2);
        assertThat(jpaEntity.getRoles()).hasSize(1);
    }

    @Test
    @DisplayName("toJpaEntity 변환 시 roles 목록이 독립적으로 복사된다")
    void toJpaEntity_shouldCreateIndependentRolesList() {
        // given
        User user = User.builder()
                .idx(1L)
                .subjectId(SubjectId.from(TEST_SUBJECT_ID))
                .name(TEST_NAME)
                .roles(Arrays.asList(RoleType.ROLE_USER))
                .email(TEST_EMAIL)
                .eno(Eno.of(TEST_ENO))
                .build();

        // when
        UserJpaEntity jpaEntity = userMapper.toJpaEntity(user);
        user.addUserRole(RoleType.ROLE_ADMIN);

        // then
        assertThat(user.getRoles()).hasSize(2);
        assertThat(jpaEntity.getRoles()).hasSize(1);
    }
}