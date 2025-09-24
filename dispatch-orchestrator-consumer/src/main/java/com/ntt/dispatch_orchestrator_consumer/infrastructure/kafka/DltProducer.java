package com.ntt.dispatch_orchestrator_consumer.infrastructure.kafka;

import com.ntt.avro.ShipmentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class DltProducer {

    public static final String TOPIC_DLT = "logistics.shipments.v1.DLT";

    private static final Logger log = LoggerFactory.getLogger(DltProducer.class);
    private final KafkaTemplate<String, ShipmentEvent> kafkaTemplate;

    public DltProducer(KafkaTemplate<String, ShipmentEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    private static String s(CharSequence cs) { return cs == null ? null : cs.toString(); }

    public void send(ShipmentEvent event, String reason) {
        String key = s(eventShipmentId(event));
        kafkaTemplate.send(TOPIC_DLT, key, event);
        log.warn("DLT:: reason='{}', shipmentId={}, attempt={}", reason, key, attemptOf(event));
    }

    // shipmentId puede ser CharSequence en Avro
    private static CharSequence eventShipmentId(ShipmentEvent e) {
        try { return (CharSequence) e.getClass().getMethod("getShipmentId").invoke(e); }
        catch (Exception ex) { return null; }
    }


    private static int attemptOf(ShipmentEvent e) {
        try {
            var m = e.getClass().getMethod("getAttemptNumber");
            var v = m.invoke(e);
            if (v instanceof Number n) return n.intValue();
        } catch (Exception ignore) { }
        try {
            var m = e.getClass().getMethod("getAttempt");
            var v = m.invoke(e);
            if (v instanceof Number n) return n.intValue();
        } catch (Exception ignore) { }
        try {
            var m = e.getClass().getMethod("getStatus");
            var v = m.invoke(e);
            if (v != null && v.toString().equalsIgnoreCase("RETRY")) return 2;
        } catch (Exception ignore) { }
        return 1;
    }
}
