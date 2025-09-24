package com.ntt.dispatch_orchestrator_consumer.infrastructure.redis;

import com.ntt.dispatch_orchestrator_consumer.repository.SnapshotCacheRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisSnapshotCacheRepository implements SnapshotCacheRepository {

    private final StringRedisTemplate redis;

    public RedisSnapshotCacheRepository(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public String getSnapshotJson(String shipmentId) {
        String key = "ship:event:" + shipmentId;
        return redis.opsForValue().get(key);
    }
}
