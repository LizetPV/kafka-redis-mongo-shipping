package com.ntt.dispatch_orchestrator_consumer.mapper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ntt.avro.ShipmentEvent;
import com.ntt.dispatch_orchestrator_consumer.model.ShipmentDoc;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class EntityMapper {

    private final ObjectMapper mapper = new ObjectMapper();

    private static String s(CharSequence cs) { return cs == null ? null : cs.toString(); }

    public ShipmentDoc toEntity(ShipmentEvent e){
        ShipmentDoc d = new ShipmentDoc();
        d.setShipmentId(s(getCs(e, "getShipmentId")));
        d.setOrderId(s(getCs(e, "getOrderId")));
        d.setCustomerId(s(getCs(e, "getCustomerId")));
        d.setAddress(s(getCs(e, "getAddress")));
        d.setCity(s(getCs(e, "getCity")));
        d.setPostalCode(s(getCs(e, "getPostalCode")));
        d.setServiceLevel(s(getCs(e, "getServiceLevel")));
        d.setCorrelationId(s(getCs(e, "getCorrelationId")));


        Long requestedAt = getEpochMillis(e, "getRequestedAt");
        if (requestedAt != null) d.setRequestedAt(requestedAt);

        return d;
    }

    public ShipmentDoc mergeSnapshot(String snapshotJson, ShipmentDoc base) {
        if (!StringUtils.hasText(snapshotJson)) return base;
        try {
            JsonNode s = mapper.readTree(snapshotJson);
            putText(s,"orderId", base::setOrderId);
            putText(s,"customerId", base::setCustomerId);
            putText(s,"address", base::setAddress);
            putText(s,"city", base::setCity);
            putText(s,"postalCode", base::setPostalCode);
            putText(s,"serviceLevel", base::setServiceLevel);
            putText(s,"correlationId", base::setCorrelationId);

            if (s.hasNonNull("requestedAt") && s.get("requestedAt").canConvertToLong()) {
                base.setRequestedAt(s.get("requestedAt").asLong());
            }

            base.setRawPayload(snapshotJson);
        } catch (Exception ignore) {
            base.setRawPayload(snapshotJson);
        }
        return base;
    }

    private interface Setter { void set(String v); }
    private void putText(JsonNode s, String field, Setter setter){
        if (s.hasNonNull(field)) setter.set(s.get(field).asText());
    }


    private static CharSequence getCs(Object obj, String getter){
        try { return (CharSequence) obj.getClass().getMethod(getter).invoke(obj); }
        catch (Exception e) { return null; }
    }

    private static Long getEpochMillis(Object obj, String getter){
        try {
            Object v = obj.getClass().getMethod(getter).invoke(obj);
            if (v instanceof Number n) return n.longValue();
            if (v instanceof java.time.Instant i) return i.toEpochMilli();
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
