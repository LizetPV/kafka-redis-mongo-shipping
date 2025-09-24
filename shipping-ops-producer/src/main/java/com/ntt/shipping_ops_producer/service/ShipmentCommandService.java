package com.ntt.shipping_ops_producer.service;

import com.ntt.shipping_ops_producer.model.ShipmentCommand;

public interface ShipmentCommandService {
    String accept(ShipmentCommand cmd); // retorna eventId
}
