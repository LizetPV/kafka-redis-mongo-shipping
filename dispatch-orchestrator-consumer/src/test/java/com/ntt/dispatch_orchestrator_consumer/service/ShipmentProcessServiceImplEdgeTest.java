package com.ntt.dispatch_orchestrator_consumer.service;

import com.ntt.avro.ShipmentEvent;
import com.ntt.dispatch_orchestrator_consumer.infrastructure.kafka.DltProducer;
import com.ntt.dispatch_orchestrator_consumer.mapper.EntityMapper;
import com.ntt.dispatch_orchestrator_consumer.model.ShipmentDoc;
import com.ntt.dispatch_orchestrator_consumer.repository.ShipmentRepo;
import com.ntt.dispatch_orchestrator_consumer.repository.SnapshotCacheRepository;
import com.ntt.dispatch_orchestrator_consumer.service.impl.ShipmentProcessServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ShipmentProcessServiceImplEdgeTest {

    ShipmentRepo repo;
    SnapshotCacheRepository cache;
    DltProducer dlt;
    EntityMapper mapper;
    Clock fixedClock;
    ShipmentProcessServiceImpl service;

    @BeforeEach
    void setUp() {
        repo  = mock(ShipmentRepo.class);
        cache = mock(SnapshotCacheRepository.class);
        dlt   = mock(DltProducer.class);
        mapper = new EntityMapper();
        fixedClock = Clock.fixed(Instant.parse("2025-09-23T00:00:00Z"), ZoneOffset.UTC);
        service = new ShipmentProcessServiceImpl(repo, cache, dlt, mapper, fixedClock);
    }

    private ShipmentEvent evt(String id, int attempt, String status) {
        return ShipmentEvent.newBuilder()
                .setShipmentId(id)
                .setOrderId("ORD")
                .setCustomerId("CUST")
                .setAddress("ADDR")
                .setCity("CITY")
                .setPostalCode("00000")
                .setServiceLevel("EXPRESS")
                .setRequestedAt(Instant.ofEpochMilli(1_700_000_000_000L))
                .setAttempt(attempt)
                .setCorrelationId("corr")
                .setStatus(status)
                .build();
    }

    @Test
    void attempt2_whenDocExists_andFieldsNull_fillFromEvent() {
        // Arrange:
        ShipmentDoc existing = new ShipmentDoc();
        existing.setShipmentId("SHP-E1");
        existing.setRequestedAt(111L); // no debe ser sobreescrito
        when(repo.findById("SHP-E1")).thenReturn(Optional.of(existing));
        when(cache.getSnapshotJson("SHP-E1")).thenReturn(null);

        // Act
        service.process(evt("SHP-E1", 2, "RETRY"));

        // Assert: se debe guardar con campos llenados desde el evento
        verify(repo).save(argThat(saved -> {
            assertThat(saved.getOrderId()).isEqualTo("ORD");
            assertThat(saved.getCustomerId()).isEqualTo("CUST");
            assertThat(saved.getAddress()).isEqualTo("ADDR");
            assertThat(saved.getCity()).isEqualTo("CITY");
            assertThat(saved.getPostalCode()).isEqualTo("00000");
            assertThat(saved.getServiceLevel()).isEqualTo("EXPRESS");
            assertThat(saved.getRequestedAt()).isEqualTo(111L); // intacto
            assertThat(saved.getAttempt()).isEqualTo(2);
            assertThat(saved.getStatus()).isEqualTo("QUEUED_CACHE");
            return true;
        }));
    }

    @Test
    void whitespaceShipmentId_goesToDLT() {
        // Arrange
        ShipmentEvent e = evt("   ", 1, "NEW");

        // Act
        service.process(e);

        // Assert
        verify(dlt).send(eq(e), eq("missing-shipmentId"));
        verify(repo, never()).save(any());
    }

    @Test
    void requestedAtNull_onEvent_doesNotSetBase() {
        // Arrange: mock para simular requestedAt nulo
        ShipmentEvent e = mock(ShipmentEvent.class);
        when(e.getShipmentId()).thenReturn("SHP-N");
        when(e.getAttempt()).thenReturn(2);
        when(e.getStatus()).thenReturn("RETRY");
        when(e.getRequestedAt()).thenReturn(null);

        when(e.getOrderId()).thenReturn("ORD");
        when(e.getCustomerId()).thenReturn("CUST");
        when(e.getAddress()).thenReturn("ADDR");
        when(e.getCity()).thenReturn("CITY");
        when(e.getPostalCode()).thenReturn("00000");
        when(e.getServiceLevel()).thenReturn("EXPRESS");
        when(e.getCorrelationId()).thenReturn("corr");

        ShipmentDoc base = new ShipmentDoc();
        base.setShipmentId("SHP-N");
        base.setRequestedAt(0L);
        when(repo.findById("SHP-N")).thenReturn(Optional.of(base));

        // Act
        service.process(e);

        // Assert
        verify(repo).save(argThat(saved -> saved.getRequestedAt() == 0L));
    }
}
