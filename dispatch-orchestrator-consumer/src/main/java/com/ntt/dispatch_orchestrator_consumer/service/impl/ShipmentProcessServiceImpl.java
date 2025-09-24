package com.ntt.dispatch_orchestrator_consumer.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ntt.avro.ShipmentEvent;
import com.ntt.dispatch_orchestrator_consumer.infrastructure.kafka.DltProducer;
import com.ntt.dispatch_orchestrator_consumer.mapper.EntityMapper;
import com.ntt.dispatch_orchestrator_consumer.model.ShipmentDoc;
import com.ntt.dispatch_orchestrator_consumer.repository.ShipmentRepo;
import com.ntt.dispatch_orchestrator_consumer.repository.SnapshotCacheRepository;
import com.ntt.dispatch_orchestrator_consumer.service.ShipmentProcessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

@Service
public class ShipmentProcessServiceImpl implements ShipmentProcessService {

    private static final Logger log = LoggerFactory.getLogger(ShipmentProcessServiceImpl.class);

    private final ShipmentRepo repo;
    private final SnapshotCacheRepository cache;
    private final DltProducer dltProducer;
    private final EntityMapper mapper;
    private final Clock clock;
    private final StringRedisTemplate redisTemplate;   // 👈 agregado
    private final ObjectMapper objectMapper = new ObjectMapper(); // 👈 agregado

    public ShipmentProcessServiceImpl(ShipmentRepo repo,
                                      SnapshotCacheRepository cache,
                                      DltProducer dltProducer,
                                      EntityMapper mapper,
                                      Clock clock,
                                      StringRedisTemplate redisTemplate) {
        this.repo = repo;
        this.cache = cache;
        this.dltProducer = dltProducer;
        this.mapper = mapper;
        this.clock = clock;
        this.redisTemplate = redisTemplate;
    }

    private static String s(CharSequence cs) { return cs == null ? null : cs.toString(); }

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

    @Override
    public void process(ShipmentEvent event) {
        String shipmentId = s(getCs(event, "getShipmentId"));
        if (shipmentId == null || shipmentId.isBlank()){
            dltProducer.send(event, "missing-shipmentId");
            return;
        }

        // 🚀 Guardar en Redis como evidencia
        try {
            String key = "shipment:" + shipmentId;
            String value = objectMapper.writeValueAsString(event);
            redisTemplate.opsForValue().set(key, value);
            log.info("✅ Guardado en Redis -> {} = {}", key, value);
        } catch (Exception ex) {
            log.error("❌ Error guardando en Redis", ex);
        }

        int attempt = attemptOf(event);
        if (attempt <= 1) processAttempt1(event, shipmentId);
        else              processAttempt2(event, shipmentId);
    }

    private void processAttempt1(ShipmentEvent e, String id){
        Instant now = clock.instant();

        Optional<ShipmentDoc> existing = repo.findById(id);
        if (existing.isPresent()){
            log.warn("Duplicate attempt1 for shipmentId={}, ignoring insert", id);
            return;
        }
        ShipmentDoc doc = mapper.toEntity(e);
        doc.setStatus("QUEUED");
        doc.setReceivedAt(now.toEpochMilli());
        doc.setAttempt(1);
        repo.save(doc);
    }

    private void processAttempt2(ShipmentEvent e, String id){
        Instant now = clock.instant();

        String snapshot = cache.getSnapshotJson(id); // puede ser null
        ShipmentDoc base = repo.findById(id).orElseGet(() -> mapper.toEntity(e));

        if (base.getOrderId() == null)      base.setOrderId(s(getCs(e,"getOrderId")));
        if (base.getCustomerId() == null)   base.setCustomerId(s(getCs(e,"getCustomerId")));
        if (base.getAddress() == null)      base.setAddress(s(getCs(e,"getAddress")));
        if (base.getCity() == null)         base.setCity(s(getCs(e,"getCity")));
        if (base.getPostalCode() == null)   base.setPostalCode(s(getCs(e,"getPostalCode")));
        if (base.getServiceLevel() == null) base.setServiceLevel(s(getCs(e,"getServiceLevel")));
        if (base.getCorrelationId() == null)base.setCorrelationId(s(getCs(e,"getCorrelationId")));

        Long requestedAt = getEpochMillis(e, "getRequestedAt");
        if (base.getRequestedAt() == 0L && requestedAt != null) base.setRequestedAt(requestedAt);

        ShipmentDoc merged = mapper.mergeSnapshot(snapshot, base);
        merged.setStatus("QUEUED_CACHE");
        merged.setProcessedAt(now.toEpochMilli());
        merged.setAttempt(2);
        repo.save(merged);
    }

    private static CharSequence getCs(Object obj, String getter){
        try { return (CharSequence) obj.getClass().getMethod(getter).invoke(obj); }
        catch (Exception e) { return null; }
    }

    private static Long getEpochMillis(Object obj, String getter){
        try {
            Object v = obj.getClass().getMethod(getter).invoke(obj);
            if (v == null) return null;
            if (v instanceof Number n) return n.longValue();
            if (v instanceof java.time.Instant i) return i.toEpochMilli();
            if (v instanceof CharSequence cs) {
                try { return Long.parseLong(cs.toString().trim()); }
                catch (NumberFormatException ignore) { return null; }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
