package com.hello.asset.application.user;

import com.hello.asset.application.user.dto.UserCacheDto;
import com.hello.asset.domain.user.exception.UserNotFoundException;
import com.hello.asset.domain.user.model.RoleType;
import com.hello.asset.domain.user.model.User;
import com.hello.asset.domain.user.model.vo.Eno;
import com.hello.asset.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserCacheService {

    private final UserRepository userRepository;

    /**
     * 사용자 고유번호(eno)로 사용자 정보를 조회
     * 조회 결과는 "users" 캐시에 저장되며, 결과가 null인 경우 캐시하지 않음
     *
     * @param eno 사용자 고유번호
     * @return 조회된 사용자 정보 DTO, 존재하지 않으면 null
     */
    @Cacheable(value = "users", key = "#eno", unless = "#result == null")
    public UserCacheDto findByEno(String eno) {
        return userRepository.findByEno(Eno.of(eno))
                .map(UserCacheDto::from)
                .orElse(null);
    }

    /**
     * 특정 사용자의 캐시를 무효
     *
     * @param eno 캐시를 삭제할 사용자의 고유번호
     */
    @CacheEvict(value = "users", key = "#eno")
    public void evictCache(String eno) {
        log.debug("User cache evicted for eno: {}", eno);
    }

    /**
     * 모든 사용자 캐시를 무효
     */
    @CacheEvict(value = "users", allEntries = true)
    public void evictAllCache() {
        log.info("All user cache evicted");
    }

    /**
     * 사용자에게 역할을 추가
     * 역할 추가 후 UserRoleAddedEvent가 발행되며, 이벤트 리스너가 캐시를 무효
     *
     * @param eno  사용자 고유번호
     * @param role 추가할 역할
     * @throws UserNotFoundException 사용자를 찾을 수 없는 경우
     */
    @Transactional
    public void addUserRole(String eno, RoleType role) {
        User user = userRepository.findByEno(Eno.of(eno))
                .orElseThrow(() -> new UserNotFoundException("User not found: " + eno));

        user.addUserRole(role);
        userRepository.save(user);

        log.info("User role added: eno={}, role={}", eno, role);
    }

    /**
     * 사용자로부터 역할을 제거
     * 역할 제거 후 UserRoleRemovedEvent가 발행되며, 이벤트 리스너가 캐시를 무효
     *
     * @param eno  사용자 고유번호
     * @param role 제거할 역할
     * @throws UserNotFoundException 사용자를 찾을 수 없는 경우
     */
    @Transactional
    public void removeUserRole(String eno, RoleType role) {
        User user = userRepository.findByEno(Eno.of(eno))
                .orElseThrow(() -> new UserNotFoundException("User not found: " + eno));

        user.removeUserRole(role);
        userRepository.save(user);

        log.info("User role removed: eno={}, role={}", eno, role);
    }

    /**
     * 사용자를 삭제하고 해당 사용자의 캐시를 무효
     *
     * @param eno 삭제할 사용자의 고유번호
     * @throws UserNotFoundException 사용자를 찾을 수 없는 경우
     */
    @Transactional
    @CacheEvict(value = "users", key = "#eno")
    public void deleteUser(String eno) {
        User user = userRepository.findByEno(Eno.of(eno))
                .orElseThrow(() -> new UserNotFoundException("User not found: " + eno));

        userRepository.delete(user);

        log.info("User deleted and cache evicted: eno={}", eno);
    }
}
