package com.ntt.dispatch_orchestrator_consumer.messaging;

import com.ntt.avro.ShipmentEvent;
import com.ntt.dispatch_orchestrator_consumer.service.ShipmentProcessService;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.Mockito.*;

class ShipmentListenerTest {

    @Test
    void onEvent_delegatesToService() {
        // Arrange
        ShipmentProcessService svc = mock(ShipmentProcessService.class);
        ShipmentListener listener = new ShipmentListener(svc);
        var e = ShipmentEvent.newBuilder()
                .setShipmentId("SHP-L")
                .setOrderId("O").setCustomerId("C").setAddress("A").setCity("X")
                .setPostalCode("000").setServiceLevel("S")
                .setRequestedAt(Instant.ofEpochMilli(1L))
                .setAttempt(1).setCorrelationId("c").setStatus("NEW")
                .build();

        // Act
        listener.onEvent(e);

        // Assert
        verify(svc).process(e);
    }
}
