package com.hello.asset.infrastructure.cache.listener;

import com.hello.asset.domain.user.event.UserRoleAddedEvent;
import com.hello.asset.domain.user.event.UserRoleRemovedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventListener {

    private static final String USER_CACHE_NAME = "users";

    private final CacheManager cacheManager;

    /**
     * 사용자 역할 추가 이벤트를 처리
     * 해당 사용자의 캐시를 무효하여 최신 정보가 조회
     *
     * @param event 사용자 역할 추가 이벤트
     */
    @EventListener
    public void handleUserRoleAdded(UserRoleAddedEvent event) {
        evictUserCache(event.eno());
        log.info("User role added event processed: eno={}, role={}", event.eno(), event.role());
    }

    /**
     * 사용자 역할 제거 이벤트를 처리
     * 해당 사용자의 캐시를 무효하여 최신 정보가 조회
     *
     * @param event 사용자 역할 제거 이벤트
     */
    @EventListener
    public void handleUserRoleRemoved(UserRoleRemovedEvent event) {
        evictUserCache(event.eno());
        log.info("User role removed event processed: eno={}, role={}", event.eno(), event.role());
    }

    /**
     * 특정 사용자의 캐시를 무효
     *
     * @param eno 캐시를 무효할 사용자의 고유번호
     */
    private void evictUserCache(String eno) {
        var cache = cacheManager.getCache(USER_CACHE_NAME);
        if (cache != null) {
            cache.evict(eno);
            log.debug("User cache evicted: eno={}", eno);
        }
    }
}