package com.hello.asset.infrastructure.redis.model;

import lombok.Getter;

@Getter
public enum RedisPrefix {
    ACCESS("access"),
    REFRESH("refresh"),
    BLACKLIST("blacklist");

    private final String prefix;

    RedisPrefix(String prefix) {
        this.prefix = prefix;
    }

    /**
     * 프리픽스와 키를 결합하여 완전한 Redis 키를 생성
     * 예: RedisPrefix.ACCESS.key("abc123") -> "access:abc123"
     *
     * @param redisKey Redis 키
     * @return "프리픽스:키" 형태의 완전한 Redis 키
     */
    public String key(String redisKey) {
        return prefix + ":" + redisKey;
    }
}
