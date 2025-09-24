package com.ntt.shipping_ops_producer.service;

import com.ntt.contracts.ShipmentEvent;
import com.ntt.shipping_ops_producer.infrastructure.kafka.ShipmentAvroProducer;
import com.ntt.shipping_ops_producer.infrastructure.redis.RedisSnapshotCacheRepository;
import com.ntt.shipping_ops_producer.mapper.EventMapper;
import com.ntt.shipping_ops_producer.model.ShipmentCommand;
import com.ntt.shipping_ops_producer.service.impl.ShipmentCommandServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ShipmentCommandServiceImplTest {

    ShipmentAvroProducer kafka;
    RedisSnapshotCacheRepository cache;
    EventMapper mapper;
    Clock fixed;
    ShipmentCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        kafka = mock(ShipmentAvroProducer.class);
        cache = mock(RedisSnapshotCacheRepository.class);
        fixed = Clock.fixed(Instant.parse("2025-09-23T01:10:00Z"), ZoneOffset.UTC);
        mapper = new EventMapper(fixed);
        service = new ShipmentCommandServiceImpl(
                kafka, cache, mapper, fixed,
                "logistics.shipments.v1", 14_400
        );
    }

    @Test
    void accept_returnsEventId_andPublishes() {
        // Arrange
        ShipmentCommand c = new ShipmentCommand();
        c.setShipmentId("SHP-7");
        c.setOrderId("ORD-7");
        c.setCustomerId("CUST-7");
        c.setAddress("A");
        c.setCity("L");
        c.setPostalCode("15000");
        c.setServiceLevel("STANDARD");
        c.setAttemptNumber(null);
        c.setRequestedAt(null);
        c.setCorrelationId(null);
        c.setStatus(null);

        // Act
        String evt = service.accept(c);

        // Assert
        assertThat(evt).isNotBlank();
        verify(cache).saveSnapshot(eq(c), any());
        verify(kafka).send(eq("logistics.shipments.v1"), any(ShipmentEvent.class));
    }

    @Test
    void accept_withoutShipmentId_throws() {
        ShipmentCommand c = new ShipmentCommand();
        assertThatThrownBy(() -> service.accept(c))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(cache, kafka);
    }
}
