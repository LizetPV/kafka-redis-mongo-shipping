package com.ntt.shipping_ops_producer.infrastructure.kafka;

import com.ntt.contracts.ShipmentEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ShipmentAvroProducer {
    private final KafkaTemplate<String, ShipmentEvent> template;

    public ShipmentAvroProducer(KafkaTemplate<String, ShipmentEvent> template) {
        this.template = template;
    }

    public void send(String topic, ShipmentEvent event){
        String key = event.getShipmentId() != null ? event.getShipmentId().toString() : null; // 👈
        template.send(topic, key, event);
    }
}
