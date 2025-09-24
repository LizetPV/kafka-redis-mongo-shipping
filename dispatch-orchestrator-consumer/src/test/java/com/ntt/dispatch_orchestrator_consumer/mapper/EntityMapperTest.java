package com.ntt.dispatch_orchestrator_consumer.mapper;

import com.ntt.avro.ShipmentEvent;
import com.ntt.dispatch_orchestrator_consumer.model.ShipmentDoc;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/** Contract-first + KISS: sin mocks, Avro real. */
class EntityMapperTest {

    private final EntityMapper mapper = new EntityMapper();

    private ShipmentEvent event() {
        return ShipmentEvent.newBuilder()
                .setShipmentId("SHP-A")
                .setOrderId("ORD-A")
                .setCustomerId("CUST-A")
                .setAddress("Av A")
                .setCity("Lima")
                .setPostalCode("15001")
                .setServiceLevel("EXPRESS")
                .setCorrelationId("corr-A")
                .setRequestedAt(Instant.ofEpochMilli(1726000000000L)) // 👈 Instant
                .setAttempt(1)
                .setStatus("NEW")
                .build();
    }

    @Test
    void toEntity_mapsAllContractFields() {
        // Arrange
        var e = event();

        // Act
        ShipmentDoc d = mapper.toEntity(e);

        // Assert
        assertThat(d.getShipmentId()).isEqualTo("SHP-A");
        assertThat(d.getOrderId()).isEqualTo("ORD-A");
        assertThat(d.getCustomerId()).isEqualTo("CUST-A");
        assertThat(d.getAddress()).isEqualTo("Av A");
        assertThat(d.getCity()).isEqualTo("Lima");
        assertThat(d.getPostalCode()).isEqualTo("15001");
        assertThat(d.getServiceLevel()).isEqualTo("EXPRESS");
        assertThat(d.getCorrelationId()).isEqualTo("corr-A");
        assertThat(d.getRequestedAt()).isEqualTo(1726000000000L);
    }

    @Test
    void mergeSnapshot_prioritizesSnapshotValues() {
        // Arrange
        ShipmentDoc base = new ShipmentDoc();
        base.setShipmentId("SHP-1");
        base.setOrderId("ORD-EVT");
        base.setCustomerId("CUST-EVT");
        base.setAddress("Av EVT");
        base.setCity("Cusco");
        base.setPostalCode("08000");
        base.setServiceLevel("STANDARD");
        base.setCorrelationId("corr-evt");
        base.setRequestedAt(1726000000000L);

        String snapshotJson = """
          {
            "orderId":"ORD-SNAP",
            "customerId":"CUST-SNAP",
            "address":"Calle Snapshot 999",
            "city":"Lima",
            "postalCode":"99999",
            "serviceLevel":"OVERNIGHT",
            "correlationId":"corr-snap",
            "requestedAt": 1727000000000
          }
        """;

        // Act
        ShipmentDoc merged = mapper.mergeSnapshot(snapshotJson, base);

        // Assert
        assertThat(merged.getOrderId()).isEqualTo("ORD-SNAP");
        assertThat(merged.getCustomerId()).isEqualTo("CUST-SNAP");
        assertThat(merged.getAddress()).isEqualTo("Calle Snapshot 999");
        assertThat(merged.getCity()).isEqualTo("Lima");
        assertThat(merged.getPostalCode()).isEqualTo("99999");
        assertThat(merged.getServiceLevel()).isEqualTo("OVERNIGHT");
        assertThat(merged.getCorrelationId()).isEqualTo("corr-snap");
        assertThat(merged.getRequestedAt()).isEqualTo(1727000000000L);
        assertThat(merged.getRawPayload()).contains("ORD-SNAP");
    }
}
