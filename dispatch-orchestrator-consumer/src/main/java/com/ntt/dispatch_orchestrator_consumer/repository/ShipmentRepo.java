package com.ntt.dispatch_orchestrator_consumer.repository;

import com.ntt.dispatch_orchestrator_consumer.model.ShipmentDoc;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ShipmentRepo extends MongoRepository<ShipmentDoc, String> {}
