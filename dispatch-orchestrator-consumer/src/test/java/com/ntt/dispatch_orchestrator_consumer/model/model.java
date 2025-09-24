package com.ntt.dispatch_orchestrator_consumer.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ShipmentDocPojoTest {

    @Test
    void gettersSetters_coverAll() {
        ShipmentDoc d = new ShipmentDoc();
        d.setShipmentId("SHP");
        d.setOrderId("ORD");
        d.setCustomerId("CUST");
        d.setAddress("ADDR");
        d.setCity("CITY");
        d.setPostalCode("00000");
        d.setServiceLevel("EXPRESS");
        d.setStatus("QUEUED");
        d.setCorrelationId("corr");
        d.setRequestedAt(1L);
        d.setReceivedAt(2L);
        d.setProcessedAt(3L);
        d.setAttempt(2);
        d.setRawPayload("{json}");

        assertThat(d.getShipmentId()).isEqualTo("SHP");
        assertThat(d.getOrderId()).isEqualTo("ORD");
        assertThat(d.getCustomerId()).isEqualTo("CUST");
        assertThat(d.getAddress()).isEqualTo("ADDR");
        assertThat(d.getCity()).isEqualTo("CITY");
        assertThat(d.getPostalCode()).isEqualTo("00000");
        assertThat(d.getServiceLevel()).isEqualTo("EXPRESS");
        assertThat(d.getStatus()).isEqualTo("QUEUED");
        assertThat(d.getCorrelationId()).isEqualTo("corr");
        assertThat(d.getRequestedAt()).isEqualTo(1L);
        assertThat(d.getReceivedAt()).isEqualTo(2L);
        assertThat(d.getProcessedAt()).isEqualTo(3L);
        assertThat(d.getAttempt()).isEqualTo(2);
        assertThat(d.getRawPayload()).isEqualTo("{json}");
    }

    @Test
    void ofId_setsOnlyId() {
        ShipmentDoc d = ShipmentDoc.ofId("SHP-X");
        assertThat(d.getShipmentId()).isEqualTo("SHP-X");
    }
}
