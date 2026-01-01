package com.hello.asset.domain.user.model;

import com.hello.asset.domain.user.event.UserRoleAddedEvent;
import com.hello.asset.domain.user.event.UserRoleRemovedEvent;
import com.hello.asset.domain.user.exception.DuplicateRoleException;
import com.hello.asset.domain.user.exception.LastRoleRemovalException;
import com.hello.asset.domain.user.exception.RoleNotFoundException;
import com.hello.asset.domain.user.model.vo.Eno;
import com.hello.asset.domain.user.model.vo.SubjectId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collection;

import static org.assertj.core.api.Assertions.*;

@DisplayName("User 도메인 로직 테스트")
class UserTest {

    private static final String TEST_ENO = "abc123DEF456";
    private static final String TEST_SUBJECT_ID = "github::12345";
    private static final String TEST_NAME = "testuser";
    private static final String TEST_EMAIL = "test@example.com";

    @Test
    @DisplayName("사용자를 생성할 수 있다")
    void create_shouldCreateUser() {
        // given
        SubjectId subjectId = SubjectId.from(TEST_SUBJECT_ID);
        Eno eno = Eno.of(TEST_ENO);

        // when
        User user = User.create(subjectId, TEST_NAME, TEST_EMAIL, eno);

        // then
        assertThat(user.getSubjectId()).isEqualTo(subjectId);
        assertThat(user.getName()).isEqualTo(TEST_NAME);
        assertThat(user.getEmail()).isEqualTo(TEST_EMAIL);
        assertThat(user.getEno()).isEqualTo(eno);
        assertThat(user.getRoleCount()).isEqualTo(0);
        assertThat(user.getIdx()).isNull();
    }

    @Test
    @DisplayName("사용자에게 역할을 추가할 수 있다")
    void addUserRole_shouldAddRole() {
        // given
        User user = createTestUser();

        // when
        user.addUserRole(RoleType.ROLE_OPERATOR);

        // then
        assertThat(user.getRoles()).containsExactly(RoleType.ROLE_OPERATOR);
        assertThat(user.hasRole(RoleType.ROLE_OPERATOR)).isTrue();
        assertThat(user.getRoleCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("중복된 역할을 추가하면 DuplicateRoleException이 발생한다")
    void addUserRole_shouldThrowExceptionWhenDuplicateRole() {
        // given
        User user = createTestUser();
        user.addUserRole(RoleType.ROLE_ADMIN);

        // when & then
        assertThatThrownBy(() -> user.addUserRole(RoleType.ROLE_ADMIN))
                .isInstanceOf(DuplicateRoleException.class)
                .hasMessageContaining("User already has role: ROLE_ADMIN");
    }

    @Test
    @DisplayName("null 역할을 추가하면 IllegalArgumentException이 발생한다")
    void addUserRole_shouldThrowExceptionWhenRoleIsNull() {
        // given
        User user = createTestUser();

        // when & then
        assertThatThrownBy(() -> user.addUserRole(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Role cannot be null");
    }

    @Test
    @DisplayName("역할 추가 시 UserRoleAddedEvent가 발행된다")
    void addUserRole_shouldRegisterUserRoleAddedEvent() {
        // given
        User user = createTestUser();

        // when
        user.addUserRole(RoleType.ROLE_OPERATOR);
        Collection<Object> events = user.getDomainEvents();

        // then
        assertThat(events).hasSize(1);
        assertThat(events).first()
                .isInstanceOf(UserRoleAddedEvent.class)
                .satisfies(event -> {
                    UserRoleAddedEvent roleEvent = (UserRoleAddedEvent) event;
                    assertThat(roleEvent.eno()).isEqualTo(TEST_ENO);
                    assertThat(roleEvent.role()).isEqualTo(RoleType.ROLE_OPERATOR);
                });
    }

    @Test
    @DisplayName("사용자로부터 역할을 제거할 수 있다")
    void removeUserRole_shouldRemoveRole() {
        // given
        User user = createTestUser();
        user.addUserRole(RoleType.ROLE_ADMIN);
        user.addUserRole(RoleType.ROLE_USER);
        user.clearDomainEvents(); // 이전 이벤트 초기화

        // when
        user.removeUserRole(RoleType.ROLE_ADMIN);

        // then
        assertThat(user.getRoles()).containsExactly(RoleType.ROLE_USER);
        assertThat(user.hasRole(RoleType.ROLE_ADMIN)).isFalse();
        assertThat(user.hasRole(RoleType.ROLE_USER)).isTrue();
        assertThat(user.getRoleCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("마지막 남은 역할을 제거하면 LastRoleRemovalException이 발생한다")
    void removeUserRole_shouldThrowExceptionWhenRemovingLastRole() {
        // given
        User user = createTestUser();
        user.addUserRole(RoleType.ROLE_USER);

        // when & then
        assertThatThrownBy(() -> user.removeUserRole(RoleType.ROLE_USER))
                .isInstanceOf(LastRoleRemovalException.class)
                .hasMessageContaining("Cannot remove last role");
    }

    @Test
    @DisplayName("보유하지 않은 역할을 제거하면 RoleNotFoundException이 발생한다")
    void removeUserRole_shouldThrowExceptionWhenRoleNotFound() {
        // given
        User user = createTestUser();
        user.addUserRole(RoleType.ROLE_USER);
        user.addUserRole(RoleType.ROLE_OPERATOR);  // 2개 이상의 역할 추가

        // when & then
        assertThatThrownBy(() -> user.removeUserRole(RoleType.ROLE_ADMIN))
                .isInstanceOf(RoleNotFoundException.class)
                .hasMessageContaining("User does not have role: ROLE_ADMIN");
    }

    @Test
    @DisplayName("null 역할을 제거하면 IllegalArgumentException이 발생한다")
    void removeUserRole_shouldThrowExceptionWhenRoleIsNull() {
        // given
        User user = createTestUser();
        user.addUserRole(RoleType.ROLE_USER);

        // when & then
        assertThatThrownBy(() -> user.removeUserRole(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Role cannot be null");
    }

    @Test
    @DisplayName("역할 제거 시 UserRoleRemovedEvent가 발행된다")
    void removeUserRole_shouldRegisterUserRoleRemovedEvent() {
        // given
        User user = createTestUser();
        user.addUserRole(RoleType.ROLE_ADMIN);
        user.addUserRole(RoleType.ROLE_USER);
        user.clearDomainEvents(); // 이전 이벤트 초기화

        // when
        user.removeUserRole(RoleType.ROLE_ADMIN);
        Collection<Object> events = user.getDomainEvents();

        // then
        assertThat(events).hasSize(1);
        assertThat(events).first()
                .isInstanceOf(UserRoleRemovedEvent.class)
                .satisfies(event -> {
                    UserRoleRemovedEvent roleEvent = (UserRoleRemovedEvent) event;
                    assertThat(roleEvent.eno()).isEqualTo(TEST_ENO);
                    assertThat(roleEvent.role()).isEqualTo(RoleType.ROLE_ADMIN);
                });
    }

    @Test
    @DisplayName("hasRole은 사용자가 특정 역할을 보유하고 있는지 확인한다")
    void hasRole_shouldReturnTrueWhenUserHasRole() {
        // given
        User user = createTestUser();
        user.addUserRole(RoleType.ROLE_ADMIN);

        // when & then
        assertThat(user.hasRole(RoleType.ROLE_ADMIN)).isTrue();
        assertThat(user.hasRole(RoleType.ROLE_USER)).isFalse();
    }

    @Test
    @DisplayName("isAdmin은 사용자가 관리자 권한을 가지고 있는지 확인한다")
    void isAdmin_shouldReturnTrueWhenUserIsAdmin() {
        // given
        User adminUser = createTestUser();
        adminUser.addUserRole(RoleType.ROLE_ADMIN);

        User normalUser = createTestUser();
        normalUser.addUserRole(RoleType.ROLE_USER);

        // when & then
        assertThat(adminUser.isAdmin()).isTrue();
        assertThat(normalUser.isAdmin()).isFalse();
    }

    @Test
    @DisplayName("getRoleCount는 사용자가 보유한 역할의 개수를 반환한다")
    void getRoleCount_shouldReturnNumberOfRoles() {
        // given
        User user = createTestUser();

        // when & then
        assertThat(user.getRoleCount()).isEqualTo(0);

        user.addUserRole(RoleType.ROLE_USER);
        assertThat(user.getRoleCount()).isEqualTo(1);

        user.addUserRole(RoleType.ROLE_ADMIN);
        assertThat(user.getRoleCount()).isEqualTo(2);

        user.addUserRole(RoleType.ROLE_OPERATOR);
        assertThat(user.getRoleCount()).isEqualTo(3);
    }

    @Test
    @DisplayName("여러 역할을 추가하고 제거할 수 있다")
    void addAndRemoveMultipleRoles() {
        // given
        User user = createTestUser();

        // when
        user.addUserRole(RoleType.ROLE_ADMIN);
        user.addUserRole(RoleType.ROLE_OPERATOR);
        user.addUserRole(RoleType.ROLE_USER);

        // then
        assertThat(user.getRoles()).containsExactlyInAnyOrder(
                RoleType.ROLE_ADMIN,
                RoleType.ROLE_OPERATOR,
                RoleType.ROLE_USER
        );

        // when
        user.clearDomainEvents(); // 이벤트 초기화
        user.removeUserRole(RoleType.ROLE_OPERATOR);

        // then
        assertThat(user.getRoles()).containsExactlyInAnyOrder(
                RoleType.ROLE_ADMIN,
                RoleType.ROLE_USER
        );
        assertThat(user.getRoleCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("도메인 이벤트는 clearDomainEvents 호출 시 초기화된다")
    void clearDomainEvents_shouldClearAllEvents() {
        // given
        User user = createTestUser();
        user.addUserRole(RoleType.ROLE_ADMIN);
        user.addUserRole(RoleType.ROLE_USER);

        // when
        Collection<Object> eventsBeforeClear = user.getDomainEvents();
        user.clearDomainEvents();
        Collection<Object> eventsAfterClear = user.getDomainEvents();

        // then
        assertThat(eventsBeforeClear).hasSize(2);
        assertThat(eventsAfterClear).isEmpty();
    }

    @Test
    @DisplayName("getDomainEvents는 이벤트 목록의 복사본을 반환한다")
    void getDomainEvents_shouldReturnCopyOfEvents() {
        // given
        User user = createTestUser();
        user.addUserRole(RoleType.ROLE_ADMIN);

        // when
        Collection<Object> events1 = user.getDomainEvents();
        Collection<Object> events2 = user.getDomainEvents();

        // then
        assertThat(events1).isNotSameAs(events2);
        assertThat(events1).isEqualTo(events2);
    }

    private User createTestUser() {
        return User.builder()
                .subjectId(SubjectId.from(TEST_SUBJECT_ID))
                .name(TEST_NAME)
                .email(TEST_EMAIL)
                .eno(Eno.of(TEST_ENO))
                .build();
    }
}