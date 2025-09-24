package com.ntt.shipping_ops_producer.controller;
import com.ntt.shipping_ops_producer.model.ShipmentCommand;
import com.ntt.shipping_ops_producer.service.ShipmentCommandService;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CommandControllerTest {

    @Test
    void create_returns202_andEventId() {
        ShipmentCommandService svc = mock(ShipmentCommandService.class);
        when(svc.accept(any())).thenReturn("evt-xyz");

        CommandController ctl = new CommandController(svc);

        ShipmentCommand cmd = new ShipmentCommand();
        cmd.setShipmentId("SHP-1");
        cmd.setOrderId("ORD-1");
        cmd.setCustomerId("CUST-1");
        cmd.setAddress("A");
        cmd.setCity("L");
        cmd.setPostalCode("15000");
        cmd.setServiceLevel("EXPRESS");

        var resp = ctl.create(cmd);

        assertThat(resp.getStatusCodeValue()).isEqualTo(202);

        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) resp.getBody(); // 👈 cast
        assertThat(body)
                .containsEntry("eventId", "evt-xyz")
                .containsEntry("shipmentId", "SHP-1");
    }
}
