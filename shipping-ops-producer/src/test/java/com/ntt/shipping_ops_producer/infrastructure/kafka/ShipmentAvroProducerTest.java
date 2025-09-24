package com.ntt.shipping_ops_producer.infrastructure.kafka;

import com.ntt.contracts.ShipmentEvent;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;

import static org.mockito.Mockito.*;

class ShipmentAvroProducerTest {

    @Test
    void send_sendsTopicKeyAndEvent() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, ShipmentEvent> tpl = mock(KafkaTemplate.class);
        ShipmentAvroProducer p = new ShipmentAvroProducer(tpl);

        ShipmentEvent e = ShipmentEvent.newBuilder()
                .setEventId("evt-1")
                .setShipmentId("SHP-1")
                .setOrderId("ORD-1")
                .setCustomerId("CUST-1")
                .setAddress("A")
                .setCity("L")
                .setPostalCode("15000")
                .setServiceLevel("EXPRESS")
                .setRequestedAt(Instant.ofEpochMilli(1L))
                .setAttemptNumber(1)
                .setCorrelationId("corr")
                .setStatus("NEW")
                .build();

        p.send("logistics.shipments.v1", e);

        verify(tpl).send("logistics.shipments.v1", "SHP-1", e);
    }
}
