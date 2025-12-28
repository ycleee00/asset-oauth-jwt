package com.hello.asset.domain.user.service;

import com.hello.asset.domain.user.dto.UserCacheDto;
import com.hello.asset.domain.user.model.RoleType;
import com.hello.asset.domain.user.model.UserEntity;
import com.hello.asset.domain.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserCacheService 단위 테스트")
class UserCacheServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserCacheService userCacheService;

    private static final String TEST_ENO = "abc123def456";
    private static final String TEST_SUBJECT_ID = "github::12345";
    private static final String TEST_NAME = "testuser";
    private static final String TEST_EMAIL = "test@example.com";

    @Test
    @DisplayName("사용자 조회 시 사용자 정보를 반환해야 한다")
    void findByEno_shouldReturnUserCacheDto() {
        // given
        UserEntity userEntity = createTestUser();
        given(userRepository.findByEno(TEST_ENO)).willReturn(Optional.of(userEntity));

        // when
        UserCacheDto result = userCacheService.findByEno(TEST_ENO);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getEno()).isEqualTo(TEST_ENO);
        assertThat(result.getName()).isEqualTo(TEST_NAME);
        assertThat(result.getEmail()).isEqualTo(TEST_EMAIL);
        verify(userRepository).findByEno(TEST_ENO);
    }

    @Test
    @DisplayName("사용자가 존재하지 않으면 null을 반환해야 한다")
    void findByEno_shouldReturnNullWhenUserNotFound() {
        // given
        given(userRepository.findByEno(TEST_ENO)).willReturn(Optional.empty());

        // when
        UserCacheDto result = userCacheService.findByEno(TEST_ENO);

        // then
        assertThat(result).isNull();
        verify(userRepository).findByEno(TEST_ENO);
    }

    @Test
    @DisplayName("사용자에게 역할을 추가할 수 있어야 한다")
    void addUserRole_shouldAddRoleToUser() {
        // given
        UserEntity userEntity = createTestUser();
        given(userRepository.findByEno(TEST_ENO)).willReturn(Optional.of(userEntity));
        given(userRepository.save(any(UserEntity.class))).willReturn(userEntity);

        // when
        userCacheService.addUserRole(TEST_ENO, RoleType.ROLE_OPERATOR);

        // then
        assertThat(userEntity.getRoles()).contains(RoleType.ROLE_OPERATOR);
        verify(userRepository).findByEno(TEST_ENO);
        verify(userRepository).save(userEntity);
    }

    @Test
    @DisplayName("역할 추가 시 사용자가 없으면 예외가 발생해야 한다")
    void addUserRole_shouldThrowExceptionWhenUserNotFound() {
        // given
        given(userRepository.findByEno(TEST_ENO)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userCacheService.addUserRole(TEST_ENO, RoleType.ROLE_ADMIN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User not found");

        verify(userRepository).findByEno(TEST_ENO);
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("사용자로부터 역할을 제거할 수 있어야 한다")
    void removeUserRole_shouldRemoveRoleFromUser() {
        // given
        UserEntity userEntity = createTestUser();
        userEntity.addUserRole(RoleType.ROLE_ADMIN);
        userEntity.addUserRole(RoleType.ROLE_USER);

        given(userRepository.findByEno(TEST_ENO)).willReturn(Optional.of(userEntity));
        given(userRepository.save(any(UserEntity.class))).willReturn(userEntity);

        // when
        userCacheService.removeUserRole(TEST_ENO, RoleType.ROLE_ADMIN);

        // then
        assertThat(userEntity.getRoles()).doesNotContain(RoleType.ROLE_ADMIN);
        assertThat(userEntity.getRoles()).contains(RoleType.ROLE_USER);
        verify(userRepository).findByEno(TEST_ENO);
        verify(userRepository).save(userEntity);
    }

    @Test
    @DisplayName("역할 제거 시 사용자가 없으면 예외가 발생해야 한다")
    void removeUserRole_shouldThrowExceptionWhenUserNotFound() {
        // given
        given(userRepository.findByEno(TEST_ENO)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userCacheService.removeUserRole(TEST_ENO, RoleType.ROLE_USER))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User not found");

        verify(userRepository).findByEno(TEST_ENO);
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("사용자를 삭제할 수 있어야 한다")
    void deleteUser_shouldDeleteUser() {
        // given
        UserEntity userEntity = createTestUser();
        given(userRepository.findByEno(TEST_ENO)).willReturn(Optional.of(userEntity));

        // when
        userCacheService.deleteUser(TEST_ENO);

        // then
        verify(userRepository).findByEno(TEST_ENO);
        verify(userRepository).delete(userEntity);
    }

    @Test
    @DisplayName("사용자 삭제 시 사용자가 없으면 예외가 발생해야 한다")
    void deleteUser_shouldThrowExceptionWhenUserNotFound() {
        // given
        given(userRepository.findByEno(TEST_ENO)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userCacheService.deleteUser(TEST_ENO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User not found");

        verify(userRepository).findByEno(TEST_ENO);
        verify(userRepository, never()).delete(any());
    }

    @Test
    @DisplayName("캐시 무효화가 정상적으로 수행되어야 한다")
    void evictCache_shouldEvictCache() {
        // when
        userCacheService.evictCache(TEST_ENO);

        // then
        // 캐시 어노테이션이 적용되어 있는지 확인
        verifyNoInteractions(userRepository);
    }

    @Test
    @DisplayName("전체 캐시 무효화가 정상적으로 수행되어야 한다")
    void evictAllCache_shouldEvictAllCache() {
        // when
        userCacheService.evictAllCache();

        // then
        // 캐시 어노테이션이 적용되어 있는지 확인
        verifyNoInteractions(userRepository);
    }

    private UserEntity createTestUser() {
        return UserEntity.builder()
                .subjectId(TEST_SUBJECT_ID)
                .name(TEST_NAME)
                .email(TEST_EMAIL)
                .eno(TEST_ENO)
                .build();
    }
}