package com.ntt.shipping_ops_producer.mapper;

import com.ntt.contracts.ShipmentEvent;
import com.ntt.shipping_ops_producer.model.ShipmentCommand;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class EventMapperTest {

    @Test
    void toAvro_mapsAllFields_andParsesIsoRequestedAt() {
        // Arrange
        Clock fixed = Clock.fixed(Instant.parse("2025-09-23T01:00:00Z"), ZoneOffset.UTC);
        EventMapper mapper = new EventMapper(fixed);
        ShipmentCommand c = new ShipmentCommand();
        c.setShipmentId("SHP-1");
        c.setOrderId("ORD-1");
        c.setCustomerId("CUST-1");
        c.setAddress("Av 123");
        c.setCity("Lima");
        c.setPostalCode("15000");
        c.setServiceLevel("EXPRESS");
        c.setCorrelationId("corr-1");
        c.setAttemptNumber(2);
        c.setStatus("RETRY");
        c.setRequestedAt("2025-09-22T10:30:00Z"); // ISO-8601

        // Act
        ShipmentEvent e = mapper.toAvro("evt-123", c);

        // Assert
        assertThat(e.getEventId()).isEqualTo("evt-123");
        assertThat(e.getShipmentId()).isEqualTo("SHP-1");
        assertThat(e.getOrderId()).isEqualTo("ORD-1");
        assertThat(e.getCustomerId()).isEqualTo("CUST-1");
        assertThat(e.getAddress()).isEqualTo("Av 123");
        assertThat(e.getCity()).isEqualTo("Lima");
        assertThat(e.getPostalCode()).isEqualTo("15000");
        assertThat(e.getServiceLevel()).isEqualTo("EXPRESS");
        assertThat(e.getAttemptNumber()).isEqualTo(2);
        assertThat(e.getStatus()).isEqualTo("RETRY");
        assertThat(e.getCorrelationId()).isEqualTo("corr-1");
        assertThat(e.getRequestedAt().toEpochMilli())
                .isEqualTo(Instant.parse("2025-09-22T10:30:00Z").toEpochMilli());
    }

    @Test
    void toAvro_defaults_whenNulls() {
        // Arrange
        Clock fixed = Clock.fixed(Instant.parse("2025-09-23T01:00:00Z"), ZoneOffset.UTC);
        EventMapper mapper = new EventMapper(fixed);
        ShipmentCommand c = new ShipmentCommand();
        c.setShipmentId("SHP-2");
        c.setOrderId("ORD-2");
        c.setCustomerId("CUST-2");
        c.setAddress("Av 456");
        c.setCity("Cusco");
        c.setPostalCode("08000");
        c.setServiceLevel("STANDARD");
        c.setAttemptNumber(null);        // -> 1
        c.setRequestedAt(null);          // -> clock
        c.setCorrelationId(null);        // -> eventId
        c.setStatus(null);               // -> "NEW" por attempt=1

        // Act
        ShipmentEvent e = mapper.toAvro("evt-999", c);

        // Assert
        assertThat(e.getAttemptNumber()).isEqualTo(1);
        assertThat(e.getStatus()).isEqualTo("NEW");
        assertThat(e.getCorrelationId()).isEqualTo("evt-999");
        assertThat(e.getRequestedAt().toEpochMilli())
                .isEqualTo(Instant.parse("2025-09-23T01:00:00Z").toEpochMilli());
    }
}
