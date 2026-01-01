package com.hello.asset.infrastructure.redis.service;

import com.hello.asset.infrastructure.redis.model.RedisPrefix;
import com.hello.asset.infrastructure.common.utils.IdUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RedisTokenService {

    private final StringRedisTemplate redisTemplate;

    private static final int MAX_RETRY = 5;

    /**
     * 토큰을 Redis에 저장하고 UUID 키를 반환
     * UUID 충돌을 방지하기 위해 최대 5회까지 재시도
     * setIfAbsent를 사용하여 기존 키가 있는 경우 새로운 UUID를 생성
     *
     * @param prefix      Redis 키 프리픽스
     * @param token       저장할 토큰 문자열
     * @param expiredTime 만료 시간 (밀리초)
     * @return 생성된 UUID 키
     * @throws IllegalStateException 최대 재시도 횟수를 초과한 경우
     */
    public String saveAndGetKey(RedisPrefix prefix, String token, long expiredTime) {
        for (int i = 0; i < MAX_RETRY; i++) {
            String redisKey = IdUtils.generateUUID();

            Boolean saved = redisTemplate.opsForValue()
                    .setIfAbsent(prefix.key(redisKey), token, expiredTime, TimeUnit.MILLISECONDS);

            if (Boolean.TRUE.equals(saved)) {
                return redisKey;
            }
        }

        throw new IllegalStateException("Failed to save " + prefix + " token");
    }

    /**
     * Redis에서 토큰을 조회
     *
     * @param prefix   Redis 키 프리픽스
     * @param redisKey Redis에 저장된 UUID 키
     * @return 조회된 토큰 문자열, 존재하지 않으면 null
     */
    public String get(RedisPrefix prefix, String redisKey) {
        return redisTemplate.opsForValue().get(prefix.key(redisKey));
    }

    /**
     * Redis에서 토큰을 삭제
     *
     * @param prefix   Redis 키 프리픽스
     * @param redisKey 삭제할 Redis 키
     * @return 삭제 성공 여부
     */
    public boolean delete(RedisPrefix prefix, String redisKey) {
        Boolean deleted = redisTemplate.delete(prefix.key(redisKey));
        return Boolean.TRUE.equals(deleted);
    }

    /**
     * 토큰을 블랙리스트에 추가
     * 로그아웃되거나 재발급된 토큰이 재사용되지 않도록 방지
     * 토큰의 남은 만료 시간만큼만 블랙리스트에 유지하여 메모리를 효율적으로 사용
     *
     * @param token         블랙리스트에 추가할 토큰
     * @param remainingTime 토큰의 남은 유효 시간 (밀리초)
     */
    public void saveBlacklist(String token, long remainingTime) {
        String blacklistKey = RedisPrefix.BLACKLIST.key(token);
        redisTemplate.opsForValue()
                .setIfAbsent(blacklistKey, "limit", remainingTime, TimeUnit.MILLISECONDS);
    }

    /**
     * 토큰이 블랙리스트에 등록되어 있는지 확인
     *
     * @param token 확인할 토큰
     * @return 블랙리스트에 존재하면 true, 아니면 false
     */
    public boolean isBlacklisted(String token) {
        Boolean exists = redisTemplate.hasKey(RedisPrefix.BLACKLIST.key(token));
        return Boolean.TRUE.equals(exists);
    }
}
