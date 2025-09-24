package com.ntt.dispatch_orchestrator_consumer.controller;
import com.ntt.dispatch_orchestrator_consumer.model.ShipmentDoc;
import com.ntt.dispatch_orchestrator_consumer.repository.ShipmentRepo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shipments")
public class QueryController {
    private final ShipmentRepo repo;
    public QueryController(ShipmentRepo repo){ this.repo = repo; }

    @GetMapping("/{shipmentId}")
    public ResponseEntity<ShipmentDoc> find(@PathVariable String shipmentId){
        return repo.findById(shipmentId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
