package com.ntt.shipping_ops_producer.infrastructure.redis;


import com.fasterxml.jackson.databind.ObjectMapper;

import com.ntt.shipping_ops_producer.model.ShipmentCommand;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;

@Repository
public class RedisSnapshotCacheRepository {

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper = new ObjectMapper();

    public RedisSnapshotCacheRepository(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public void saveSnapshot(ShipmentCommand cmd, Duration ttl) {
        try {
            String key = "ship:event:" + cmd.getShipmentId();
            String json = mapper.writeValueAsString(cmd);
            redis.opsForValue().set(key, json, ttl);
        } catch (Exception e) {
            throw new RuntimeException("Error serializando snapshot", e);
        }
    }
}
