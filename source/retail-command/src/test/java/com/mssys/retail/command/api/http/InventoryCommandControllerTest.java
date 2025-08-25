package com.mssys.retail.command.api.http;

import com.mssys.retail.command.api.ports.in.InventoryApplicationService;
import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.inventory.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = InventoryCommandController.class)
@Import(GlobalExceptionHandler.class)
class InventoryCommandControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private InventoryApplicationService service;

    // ------------------------ /restock ------------------------
    @Test
    void should_restock_and_return_200_when_payload_is_valid() throws Exception {
        String body = """
          {"productId":"%s","warehouseId":"%s","quantity":15,"location":"A1-B2","batchNumber":"L-123","expirationDate":"2030-12-31T00:00:00"}
        """.formatted(UUID.randomUUID(), UUID.randomUUID());

        mvc.perform(post("/api/commands/inventories/restock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(service).restock(any(RestockInventoryCommand.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_return_400_when_restock_body_is_malformed() throws Exception {
        mvc.perform(post("/api/commands/inventories/restock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("MALFORMED_JSON"))
                .andExpect(jsonPath("$.message").exists());

        verifyNoInteractions(service);
    }

    @Test
    void should_return_400_when_service_throws_on_restock() throws Exception {
        doThrow(new CommandBusinessException("restock error")).when(service).restock(any(RestockInventoryCommand.class));
        String body = """
          {"productId":"%s","warehouseId":"%s","quantity":10}
        """.formatted(UUID.randomUUID(), UUID.randomUUID());

        mvc.perform(post("/api/commands/inventories/restock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").exists());

        verify(service).restock(any(RestockInventoryCommand.class));
        verifyNoMoreInteractions(service);
    }

    // ------------------------ /reserve ------------------------
    @Test
    void should_reserve_and_return_200_when_payload_is_valid() throws Exception {
        String body = """
          {"productId":"%s","warehouseId":"%s","quantity":3}
        """.formatted(UUID.randomUUID(), UUID.randomUUID());

        mvc.perform(post("/api/commands/inventories/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(service).reserve(any(ReserveInventoryCommand.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_return_400_when_reserve_body_is_malformed() throws Exception {
        mvc.perform(post("/api/commands/inventories/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("MALFORMED_JSON"))
                .andExpect(jsonPath("$.message").exists());

        verifyNoInteractions(service);
    }

    @Test
    void should_return_400_when_service_throws_on_reserve() throws Exception {
        doThrow(new CommandBusinessException("reserve error")).when(service).reserve(any(ReserveInventoryCommand.class));
        String body = """
          {"productId":"%s","warehouseId":"%s","quantity":1}
        """.formatted(UUID.randomUUID(), UUID.randomUUID());

        mvc.perform(post("/api/commands/inventories/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").exists());

        verify(service).reserve(any(ReserveInventoryCommand.class));
        verifyNoMoreInteractions(service);
    }

    // ------------------------ /cancel-reservation ------------------------
    @Test
    void should_cancel_reservation_and_return_200_when_payload_is_valid() throws Exception {
        String body = """
          {"productId":"%s", "warehouseId":"%s", "quantity":"%s"}
        """.formatted(UUID.randomUUID(), UUID.randomUUID(), 5);

        mvc.perform(post("/api/commands/inventories/cancel-reservation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(service).cancelReservation(any(CancelReservationCommand.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_return_400_when_cancel_body_is_malformed() throws Exception {
        mvc.perform(post("/api/commands/inventories/cancel-reservation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("MALFORMED_JSON"))
                .andExpect(jsonPath("$.message").exists());

        verifyNoInteractions(service);
    }

    @Test
    void should_return_400_when_service_throws_on_cancel() throws Exception {
        doThrow(new CommandBusinessException("cancel error")).when(service).cancelReservation(any(CancelReservationCommand.class));
        String body = """
          {"productId":"%s","warehouseId":"%s","quantity":1}
        """.formatted(UUID.randomUUID(), UUID.randomUUID());

        mvc.perform(post("/api/commands/inventories/cancel-reservation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").exists());

        verify(service).cancelReservation(any(CancelReservationCommand.class));
        verifyNoMoreInteractions(service);
    }

    // ------------------------ /sale ------------------------
    @Test
    void should_register_sale_and_return_200_when_payload_is_valid() throws Exception {
        String body = """
          {"productId":"%s","warehouseId":"%s","quantity":2,"price":19.90}
        """.formatted(UUID.randomUUID(), UUID.randomUUID());

        mvc.perform(post("/api/commands/inventories/sale")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(service).registerSale(any(RegisterSaleCommand.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_return_400_when_sale_body_is_malformed() throws Exception {
        mvc.perform(post("/api/commands/inventories/sale")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("MALFORMED_JSON"))
                .andExpect(jsonPath("$.message").exists());

        verifyNoInteractions(service);
    }

    @Test
    void should_return_400_when_service_throws_on_sale() throws Exception {
        doThrow(new CommandBusinessException("sale error")).when(service).registerSale(any(RegisterSaleCommand.class));
        String body = """
          {"productId":"%s","warehouseId":"%s","quantity":1,"price":10.0}
        """.formatted(UUID.randomUUID(), UUID.randomUUID());

        mvc.perform(post("/api/commands/inventories/sale")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").exists());

        verify(service).registerSale(any(RegisterSaleCommand.class));
        verifyNoMoreInteractions(service);
    }

    // ------------------------ /damage ------------------------
    @Test
    void should_adjust_damage_and_return_200_when_payload_is_valid() throws Exception {
        String body = """
          {"productId":"%s","warehouseId":"%s","quantity":1,"reason":"broken"}
        """.formatted(UUID.randomUUID(), UUID.randomUUID());

        mvc.perform(post("/api/commands/inventories/damage")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(service).adjustDamage(any(AdjustDamageCommand.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_return_400_when_damage_body_is_malformed() throws Exception {
        mvc.perform(post("/api/commands/inventories/damage")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("MALFORMED_JSON"))
                .andExpect(jsonPath("$.message").exists());

        verifyNoInteractions(service);
    }

    // ------------------------ /thresholds ------------------------
    @Test
    void should_set_thresholds_and_return_200_when_payload_is_valid() throws Exception {
        String body = """
          {"productId":"%s","warehouseId":"%s","minimumStockLevel":5,"maximumStockLevel":50}
        """.formatted(UUID.randomUUID(), UUID.randomUUID());

        mvc.perform(post("/api/commands/inventories/thresholds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(service).setThresholds(any(SetThresholdsCommand.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_return_400_when_thresholds_body_is_malformed() throws Exception {
        mvc.perform(post("/api/commands/inventories/thresholds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("MALFORMED_JSON"))
                .andExpect(jsonPath("$.message").exists());

        verifyNoInteractions(service);
    }

    @Test
    void should_return_400_when_service_throws_on_thresholds() throws Exception {
        doThrow(new CommandBusinessException("threshold error")).when(service).setThresholds(any(SetThresholdsCommand.class));
        String body = """
          {"productId":"%s","warehouseId":"%s","minimumStockLevel":1,"maximumStockLevel":10}
        """.formatted(UUID.randomUUID(), UUID.randomUUID());

        mvc.perform(post("/api/commands/inventories/thresholds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").exists());

        verify(service).setThresholds(any(SetThresholdsCommand.class));
        verifyNoMoreInteractions(service);
    }

    // ------------------------ /move ------------------------
    @Test
    void should_move_stock_and_return_200_when_payload_is_valid() throws Exception {
        String body = """
          {"productId":"%s","fromWarehouseId":"%s","toWarehouseId":"%s","quantity":4}
        """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());

        mvc.perform(post("/api/commands/inventories/move")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(service).moveStock(any(MoveStockCommand.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_return_400_when_move_body_is_malformed() throws Exception {
        mvc.perform(post("/api/commands/inventories/move")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("MALFORMED_JSON"))
                .andExpect(jsonPath("$.message").exists());

        verifyNoInteractions(service);
    }

    @Test
    void should_return_400_when_service_throws_on_move() throws Exception {
        doThrow(new CommandBusinessException("move error")).when(service).moveStock(any(MoveStockCommand.class));
        String body = """
          {"productId":"%s","fromWarehouseId":"%s","toWarehouseId":"%s","quantity":1}
        """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());

        mvc.perform(post("/api/commands/inventories/move")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").exists());

        verify(service).moveStock(any(MoveStockCommand.class));
        verifyNoMoreInteractions(service);
    }
}
