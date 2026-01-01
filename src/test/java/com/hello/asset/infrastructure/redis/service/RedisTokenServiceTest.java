package com.hello.asset.infrastructure.redis.service;

import com.hello.asset.infrastructure.redis.model.RedisPrefix;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("RedisTokenService 단위 테스트")
class RedisTokenServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private RedisTokenService redisTokenService;

    private static final String TEST_TOKEN = "Bearer test.jwt.token";
    private static final long TEST_EXPIRE_TIME = 86400000L;

    @Test
    @DisplayName("토큰을 Redis에 저장하고 UUID 키를 반환해야 한다")
    void save_shouldSaveTokenAndReturnUuid() {
        // given
        given(redisTemplate.opsForValue()).willReturn(valueOperations);
        given(valueOperations.setIfAbsent(anyString(), eq(TEST_TOKEN), eq(TEST_EXPIRE_TIME), eq(TimeUnit.MILLISECONDS)))
                .willReturn(true);

        // when
        String redisKey = redisTokenService.saveAndGetKey(RedisPrefix.REFRESH, TEST_TOKEN, TEST_EXPIRE_TIME);

        // then
        assertThat(redisKey).isNotNull();
        assertThat(redisKey).hasSize(32);
        verify(valueOperations, times(1)).setIfAbsent(
                startsWith("refresh:"),
                eq(TEST_TOKEN),
                eq(TEST_EXPIRE_TIME),
                eq(TimeUnit.MILLISECONDS)
        );
    }

    @Test
    @DisplayName("UUID 충돌 시 재시도 후 저장에 성공해야 한다")
    void save_shouldRetryOnCollision() {
        // given
        given(redisTemplate.opsForValue()).willReturn(valueOperations);
        given(valueOperations.setIfAbsent(anyString(), eq(TEST_TOKEN), eq(TEST_EXPIRE_TIME), eq(TimeUnit.MILLISECONDS)))
                .willReturn(false)
                .willReturn(false)
                .willReturn(true);

        // when
        String redisKey = redisTokenService.saveAndGetKey(RedisPrefix.ACCESS, TEST_TOKEN, TEST_EXPIRE_TIME);

        // then
        assertThat(redisKey).isNotNull();
        assertThat(redisKey).hasSize(32);
        verify(valueOperations, times(3)).setIfAbsent(
                anyString(),
                eq(TEST_TOKEN),
                eq(TEST_EXPIRE_TIME),
                eq(TimeUnit.MILLISECONDS)
        );
    }

    @Test
    @DisplayName("최대 재시도 횟수 초과 시 예외가 발생해야 한다")
    void save_shouldThrowExceptionWhenMaxRetryExceeded() {
        // given
        given(redisTemplate.opsForValue()).willReturn(valueOperations);
        given(valueOperations.setIfAbsent(anyString(), eq(TEST_TOKEN), eq(TEST_EXPIRE_TIME), eq(TimeUnit.MILLISECONDS)))
                .willReturn(false);

        // when & then
        assertThatThrownBy(() -> redisTokenService.saveAndGetKey(RedisPrefix.REFRESH, TEST_TOKEN, TEST_EXPIRE_TIME))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Failed to save REFRESH token");

        verify(valueOperations, times(5)).setIfAbsent(
                anyString(),
                eq(TEST_TOKEN),
                eq(TEST_EXPIRE_TIME),
                eq(TimeUnit.MILLISECONDS)
        );
    }

    @Test
    @DisplayName("Redis에서 토큰을 조회할 수 있어야 한다")
    void get_shouldReturnToken() {
        // given
        given(redisTemplate.opsForValue()).willReturn(valueOperations);
        String redisKey = "test-uuid-key";
        String expectedKey = "refresh:test-uuid-key";
        given(valueOperations.get(expectedKey)).willReturn(TEST_TOKEN);

        // when
        String token = redisTokenService.get(RedisPrefix.REFRESH, redisKey);

        // then
        assertThat(token).isEqualTo(TEST_TOKEN);
        verify(valueOperations).get(expectedKey);
    }

    @Test
    @DisplayName("존재하지 않는 키 조회 시 null을 반환해야 한다")
    void get_shouldReturnNullWhenKeyNotExists() {
        // given
        given(redisTemplate.opsForValue()).willReturn(valueOperations);
        String redisKey = "non-existent-key";
        String expectedKey = "access:non-existent-key";
        given(valueOperations.get(expectedKey)).willReturn(null);

        // when
        String token = redisTokenService.get(RedisPrefix.ACCESS, redisKey);

        // then
        assertThat(token).isNull();
        verify(valueOperations).get(expectedKey);
    }

    @Test
    @DisplayName("Redis에서 토큰을 삭제할 수 있어야 한다")
    void delete_shouldDeleteToken() {
        // given
        String redisKey = "test-uuid-key";
        String expectedKey = "refresh:test-uuid-key";
        given(redisTemplate.delete(expectedKey)).willReturn(true);

        // when
        boolean deleted = redisTokenService.delete(RedisPrefix.REFRESH, redisKey);

        // then
        assertThat(deleted).isTrue();
        verify(redisTemplate).delete(expectedKey);
    }

    @Test
    @DisplayName("존재하지 않는 키 삭제 시 false를 반환해야 한다")
    void delete_shouldReturnFalseWhenKeyNotExists() {
        // given
        String redisKey = "non-existent-key";
        String expectedKey = "access:non-existent-key";
        given(redisTemplate.delete(expectedKey)).willReturn(false);

        // when
        boolean deleted = redisTokenService.delete(RedisPrefix.ACCESS, redisKey);

        // then
        assertThat(deleted).isFalse();
        verify(redisTemplate).delete(expectedKey);
    }

    @Test
    @DisplayName("토큰을 블랙리스트에 추가할 수 있어야 한다")
    void saveBlacklist_shouldAddTokenToBlacklist() {
        // given
        given(redisTemplate.opsForValue()).willReturn(valueOperations);
        long remainingTime = 3600000L;
        String expectedKey = "blacklist:" + TEST_TOKEN;

        // when
        redisTokenService.saveBlacklist(TEST_TOKEN, remainingTime);

        // then
        verify(valueOperations).setIfAbsent(
                eq(expectedKey),
                eq("limit"),
                eq(remainingTime),
                eq(TimeUnit.MILLISECONDS)
        );
    }

    @Test
    @DisplayName("블랙리스트에 등록된 토큰을 확인할 수 있어야 한다")
    void isBlacklisted_shouldReturnTrueForBlacklistedToken() {
        // given
        String expectedKey = "blacklist:" + TEST_TOKEN;
        given(redisTemplate.hasKey(expectedKey)).willReturn(true);

        // when
        boolean isBlacklisted = redisTokenService.isBlacklisted(TEST_TOKEN);

        // then
        assertThat(isBlacklisted).isTrue();
        verify(redisTemplate).hasKey(expectedKey);
    }

    @Test
    @DisplayName("블랙리스트에 없는 토큰은 false를 반환해야 한다")
    void isBlacklisted_shouldReturnFalseForNonBlacklistedToken() {
        // given
        String expectedKey = "blacklist:" + TEST_TOKEN;
        given(redisTemplate.hasKey(expectedKey)).willReturn(false);

        // when
        boolean isBlacklisted = redisTokenService.isBlacklisted(TEST_TOKEN);

        // then
        assertThat(isBlacklisted).isFalse();
        verify(redisTemplate).hasKey(expectedKey);
    }

    @Test
    @DisplayName("각 RedisPrefix에 따라 올바른 키 형식을 사용해야 한다")
    void save_shouldUseCorrectKeyFormat() {
        // given
        given(redisTemplate.opsForValue()).willReturn(valueOperations);
        given(valueOperations.setIfAbsent(anyString(), eq(TEST_TOKEN), eq(TEST_EXPIRE_TIME), eq(TimeUnit.MILLISECONDS)))
                .willReturn(true);

        // when
        redisTokenService.saveAndGetKey(RedisPrefix.ACCESS, TEST_TOKEN, TEST_EXPIRE_TIME);

        // then
        verify(valueOperations).setIfAbsent(
                startsWith("access:"),
                eq(TEST_TOKEN),
                eq(TEST_EXPIRE_TIME),
                eq(TimeUnit.MILLISECONDS)
        );
    }
}