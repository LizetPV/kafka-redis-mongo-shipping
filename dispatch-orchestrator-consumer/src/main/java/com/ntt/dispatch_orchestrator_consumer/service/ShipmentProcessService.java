package com.ntt.dispatch_orchestrator_consumer.service;


import com.ntt.avro.ShipmentEvent;

public interface ShipmentProcessService {
    void process(ShipmentEvent event);
}