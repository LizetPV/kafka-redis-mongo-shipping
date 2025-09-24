package com.ntt.shipping_ops_producer.mapper;

import com.ntt.contracts.ShipmentEvent;
import com.ntt.shipping_ops_producer.model.ShipmentCommand;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;

@Component
public class EventMapper {
    private final Clock clock;
    public EventMapper(Clock clock){ this.clock = clock; }

    public ShipmentEvent toAvro(String eventId, ShipmentCommand c){
        int attempt = (c.getAttemptNumber() != null) ? c.getAttemptNumber() : 1;

        long requestedAtMillis = (c.getRequestedAt() != null && !c.getRequestedAt().isBlank())
                ? Instant.parse(c.getRequestedAt()).toEpochMilli()
                : clock.millis();

        String status = (c.getStatus() != null && !c.getStatus().isBlank())
                ? c.getStatus()
                : (attempt <= 1 ? "NEW" : "RETRY");

        String correlation = (c.getCorrelationId() != null && !c.getCorrelationId().isBlank())
                ? c.getCorrelationId()
                : eventId; // fallback

        return ShipmentEvent.newBuilder()
                .setEventId(eventId)
                .setShipmentId(c.getShipmentId())
                .setOrderId(c.getOrderId())
                .setCustomerId(c.getCustomerId())
                .setAddress(c.getAddress())
                .setCity(c.getCity())
                .setPostalCode(c.getPostalCode())
                .setServiceLevel(c.getServiceLevel())
                .setRequestedAt(Instant.ofEpochMilli(requestedAtMillis))
                .setAttemptNumber(attempt)
                .setCorrelationId(correlation)
                .setStatus(status)
                .build();
    }
}
