package com.ntt.dispatch_orchestrator_consumer.repository;

public interface SnapshotCacheRepository {
    String getSnapshotJson(String shipmentId); // retorna JSON del request del producer o null
}
