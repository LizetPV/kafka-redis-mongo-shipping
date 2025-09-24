package com.ntt.dispatch_orchestrator_consumer.infrastructure.kafka;
import com.ntt.avro.ShipmentEvent;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;

import static org.mockito.Mockito.*;

class DltProducerExtraTest {

    @Test
    void send_withNullKey_isSent() {
        // Arrange
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, ShipmentEvent> template = mock(KafkaTemplate.class);
        DltProducer producer = new DltProducer(template);

        ShipmentEvent e = mock(ShipmentEvent.class);
        when(e.getShipmentId()).thenReturn(null);              // key nulo
        when(e.getAttempt()).thenReturn(1);                    // ruta directa
        when(e.getStatus()).thenReturn("NEW");
        when(e.getOrderId()).thenReturn("O"); when(e.getCustomerId()).thenReturn("C");
        when(e.getAddress()).thenReturn("A"); when(e.getCity()).thenReturn("X");
        when(e.getPostalCode()).thenReturn("000"); when(e.getServiceLevel()).thenReturn("S");
        when(e.getRequestedAt()).thenReturn(Instant.ofEpochMilli(1L));
        when(e.getCorrelationId()).thenReturn("c");

        // Act
        producer.send(e, "any");

        // Assert
        verify(template).send(DltProducer.TOPIC_DLT, null, e);
    }

    @Test
    void send_attemptFallbackByStatus_whenGetAttemptThrows() {
        // Arrange
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, ShipmentEvent> template = mock(KafkaTemplate.class);
        DltProducer producer = new DltProducer(template);

        ShipmentEvent e = mock(ShipmentEvent.class);
        when(e.getShipmentId()).thenReturn("SHP-F");
        when(e.getAttempt()).thenThrow(new RuntimeException("boom")); // fuerza fallback
        when(e.getStatus()).thenReturn("RETRY");                      // → 2
        when(e.getOrderId()).thenReturn("O"); when(e.getCustomerId()).thenReturn("C");
        when(e.getAddress()).thenReturn("A"); when(e.getCity()).thenReturn("X");
        when(e.getPostalCode()).thenReturn("000"); when(e.getServiceLevel()).thenReturn("S");
        when(e.getRequestedAt()).thenReturn(Instant.ofEpochMilli(1L));
        when(e.getCorrelationId()).thenReturn("c");

        // Act
        producer.send(e, "reason");

        // Assert (no comprobamos logs; solo que se intentó enviar con el topic correcto)
        verify(template).send(DltProducer.TOPIC_DLT, "SHP-F", e);
    }
}
