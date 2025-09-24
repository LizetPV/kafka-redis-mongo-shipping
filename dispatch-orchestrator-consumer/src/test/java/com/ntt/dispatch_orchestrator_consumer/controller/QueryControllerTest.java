package com.ntt.dispatch_orchestrator_consumer.controller;

import com.ntt.dispatch_orchestrator_consumer.model.ShipmentDoc;
import com.ntt.dispatch_orchestrator_consumer.repository.ShipmentRepo;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class QueryControllerTest {

    @Test
    void find_returns200_whenFound() {
        // Arrange
        ShipmentRepo repo = mock(ShipmentRepo.class);
        ShipmentDoc doc = new ShipmentDoc(); doc.setShipmentId("SHP-1");
        when(repo.findById("SHP-1")).thenReturn(Optional.of(doc));
        QueryController ctl = new QueryController(repo);

        // Act
        var resp = ctl.find("SHP-1");

        // Assert
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody().getShipmentId()).isEqualTo("SHP-1");
    }

    @Test
    void find_returns404_whenMissing() {
        // Arrange
        ShipmentRepo repo = mock(ShipmentRepo.class);
        when(repo.findById("SHP-404")).thenReturn(Optional.empty());
        QueryController ctl = new QueryController(repo);

        // Act
        var resp = ctl.find("SHP-404");

        // Assert
        assertThat(resp.getStatusCode().is4xxClientError()).isTrue();
        assertThat(resp.getStatusCodeValue()).isEqualTo(404);
    }
}
