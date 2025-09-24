package com.ntt.dispatch_orchestrator_consumer.mapper;

import com.ntt.dispatch_orchestrator_consumer.model.ShipmentDoc;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EntityMapperMoreTest {

    private final EntityMapper mapper = new EntityMapper();

    @Test
    void mergeSnapshot_partial_fields_onlyOverrideThosePresent() {
        // Arrange
        ShipmentDoc base = new ShipmentDoc();
        base.setShipmentId("SHP-P");
        base.setOrderId("ORD-BASE");
        base.setCustomerId("CUST-BASE");
        base.setAddress("ADDR-BASE");
        base.setCity("CITY-BASE");
        base.setPostalCode("00000");
        base.setServiceLevel("STANDARD");
        base.setCorrelationId("corr-base");
        base.setRequestedAt(123L);

        String partial = """
          { "address":"ADDR-SNAP", "serviceLevel":"EXPRESS" }
        """;

        // Act
        ShipmentDoc merged = mapper.mergeSnapshot(partial, base);

        // Assert: solo los presentes cambian
        assertThat(merged.getAddress()).isEqualTo("ADDR-SNAP");
        assertThat(merged.getServiceLevel()).isEqualTo("EXPRESS");
        assertThat(merged.getOrderId()).isEqualTo("ORD-BASE");
        assertThat(merged.getCustomerId()).isEqualTo("CUST-BASE");
        assertThat(merged.getRequestedAt()).isEqualTo(123L);
    }

    @Test
    void mergeSnapshot_withoutRequestedAt_keepsBaseRequestedAt() {
        // Arrange
        ShipmentDoc base = new ShipmentDoc();
        base.setShipmentId("SHP-R");
        base.setRequestedAt(777L);

        String noRequested = """
          { "orderId":"ORD-X" }
        """;

        // Act
        ShipmentDoc out = mapper.mergeSnapshot(noRequested, base);

        // Assert
        assertThat(out.getRequestedAt()).isEqualTo(777L);
        assertThat(out.getOrderId()).isEqualTo("ORD-X");
    }
}
