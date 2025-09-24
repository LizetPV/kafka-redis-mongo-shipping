package com.ntt.shipping_ops_producer.service.impl;


import com.ntt.contracts.ShipmentEvent;
import com.ntt.shipping_ops_producer.infrastructure.kafka.ShipmentAvroProducer;
import com.ntt.shipping_ops_producer.infrastructure.redis.RedisSnapshotCacheRepository;
import com.ntt.shipping_ops_producer.mapper.EventMapper;
import com.ntt.shipping_ops_producer.model.ShipmentCommand;
import com.ntt.shipping_ops_producer.service.ShipmentCommandService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.util.UUID;

@Service
public class ShipmentCommandServiceImpl implements ShipmentCommandService {

    private final ShipmentAvroProducer producer;
    private final RedisSnapshotCacheRepository cache;
    private final EventMapper mapper;
    private final Clock clock;

    private final String topic;
    private final Duration snapshotTtl;

    public ShipmentCommandServiceImpl(
            ShipmentAvroProducer producer,
            RedisSnapshotCacheRepository cache,
            EventMapper mapper,
            Clock clock,
            @Value("${app.kafka.topic:logistics.shipments.v1}") String topic,
            @Value("${app.snapshot-ttl-seconds:14400}") long ttlSeconds
    ) {
        this.producer = producer;
        this.cache = cache;
        this.mapper = mapper;
        this.clock = clock;
        this.topic = topic;
        this.snapshotTtl = Duration.ofSeconds(ttlSeconds);
    }

    @Override
    public String accept(ShipmentCommand cmd) {
        if (cmd.getShipmentId() == null || cmd.getShipmentId().isBlank())
            throw new IllegalArgumentException("shipmentId is required");

        // 1) Genera eventId
        String eventId = UUID.randomUUID().toString();

        // 2) Guarda snapshot JSON con TTL
        cache.saveSnapshot(cmd, snapshotTtl);

        // 3) Mapea y publica evento Avro al topic del caso
        ShipmentEvent event = mapper.toAvro(eventId, cmd);
        producer.send(topic, event);

        // 4) Devuelve el UUID
        return eventId;
    }
}
