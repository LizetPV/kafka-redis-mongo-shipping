package com.ntt.shipping_ops_producer.infrastructure.redis;
import com.ntt.shipping_ops_producer.model.ShipmentCommand;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.mockito.Mockito.*;

class RedisSnapshotCacheRepositoryTest {

    @Test
    void saveSnapshot_usesKeyAndTtl() throws Exception {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, String> ops = (ValueOperations<String, String>) mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(ops);

        RedisSnapshotCacheRepository repo = new RedisSnapshotCacheRepository(redis);

        ShipmentCommand c = new ShipmentCommand();
        c.setShipmentId("SHP-1");
        c.setOrderId("ORD-1");
        c.setCustomerId("CUST-1");
        c.setAddress("A");
        c.setCity("L");
        c.setPostalCode("15000");
        c.setServiceLevel("EXPRESS");

        repo.saveSnapshot(c, Duration.ofHours(4));

        verify(ops).set(startsWith("ship:event:SHP-1"), anyString(), eq(Duration.ofHours(4)));
    }
}
