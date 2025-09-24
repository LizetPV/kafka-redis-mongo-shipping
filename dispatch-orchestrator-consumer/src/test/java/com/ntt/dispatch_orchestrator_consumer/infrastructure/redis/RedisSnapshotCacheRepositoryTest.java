package com.ntt.dispatch_orchestrator_consumer.infrastructure.redis;


import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class RedisSnapshotCacheRepositoryTest {

    @Test
    void getSnapshotJson_returnsValue() {
        // Arrange
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, String> ops = (ValueOperations<String, String>) mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(ops);
        when(ops.get("ship:event:SHP-1")).thenReturn("{json}");
        var repo = new RedisSnapshotCacheRepository(redis);

        // Act
        String got = repo.getSnapshotJson("SHP-1");

        // Assert
        assertThat(got).isEqualTo("{json}");
    }

    @Test
    void getSnapshotJson_returnsNull_whenMissing() {
        // Arrange
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, String> ops = (ValueOperations<String, String>) mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(ops);
        when(ops.get("ship:event:SHP-0")).thenReturn(null);
        var repo = new RedisSnapshotCacheRepository(redis);

        // Act
        String got = repo.getSnapshotJson("SHP-0");

        // Assert
        assertThat(got).isNull();
    }
}
