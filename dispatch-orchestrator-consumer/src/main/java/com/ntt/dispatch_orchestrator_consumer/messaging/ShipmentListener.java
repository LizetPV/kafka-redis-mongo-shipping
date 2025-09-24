package com.ntt.dispatch_orchestrator_consumer.messaging;

import com.ntt.avro.ShipmentEvent;
import com.ntt.dispatch_orchestrator_consumer.service.ShipmentProcessService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ShipmentListener {
    private final ShipmentProcessService service;
    public ShipmentListener(ShipmentProcessService service){ this.service = service; }

    @KafkaListener(
            topics = "logistics.shipments.v1",
            groupId = "${app.kafka.group-id:dispatch-g1}",
            containerFactory = "avroKafkaListenerContainerFactory"
    )
    public void onEvent(ShipmentEvent event) {
        service.process(event);
    }
}
