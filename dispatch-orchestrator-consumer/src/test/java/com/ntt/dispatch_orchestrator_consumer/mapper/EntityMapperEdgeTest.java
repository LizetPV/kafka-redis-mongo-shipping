package com.ntt.dispatch_orchestrator_consumer.mapper;
import com.ntt.dispatch_orchestrator_consumer.model.ShipmentDoc;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EntityMapperEdgeTest {

    private final EntityMapper mapper = new EntityMapper();

    @Test
    void mergeSnapshot_returnsBase_whenEmptySnapshot() {
        // Arrange
        ShipmentDoc base = new ShipmentDoc();
        base.setShipmentId("SHP-1");
        // Act
        ShipmentDoc out1 = mapper.mergeSnapshot("", base);
        ShipmentDoc out2 = mapper.mergeSnapshot("   ", base);
        // Assert
        assertThat(out1).isSameAs(base);
        assertThat(out2).isSameAs(base);
    }

    @Test
    void mergeSnapshot_setsRawPayload_whenMalformedJson() {
        // Arrange
        ShipmentDoc base = new ShipmentDoc(); base.setShipmentId("SHP-1");
        String bad = "{mal-json}";
        // Act
        ShipmentDoc out = mapper.mergeSnapshot(bad, base);
        // Assert
        assertThat(out.getRawPayload()).isEqualTo(bad);
    }
}
