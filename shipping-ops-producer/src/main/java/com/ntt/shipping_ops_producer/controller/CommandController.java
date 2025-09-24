package com.ntt.shipping_ops_producer.controller;
import com.ntt.shipping_ops_producer.model.ShipmentCommand;
import com.ntt.shipping_ops_producer.service.ShipmentCommandService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/shipments")
public class CommandController {

    private final ShipmentCommandService service;
    public CommandController(ShipmentCommandService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody ShipmentCommand cmd){
        String eventId = service.accept(cmd);
        return ResponseEntity.accepted().body(Map.of(
                "eventId", eventId,         //  requerido por el caso
                "shipmentId", cmd.getShipmentId(),
                "status", cmd.getStatus() != null ? cmd.getStatus()
                        : ((cmd.getAttemptNumber() != null && cmd.getAttemptNumber() > 1) ? "RETRY" : "NEW")
        ));
    }
}

