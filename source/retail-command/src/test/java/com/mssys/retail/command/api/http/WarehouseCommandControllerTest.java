package com.mssys.retail.command.api.http;

import com.mssys.retail.command.api.ports.in.WarehouseApplicationService;
import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.warehouse.CreateWarehouseCommand;
import com.mssys.retail.command.application.command.warehouse.DeleteWarehouseCommand;
import com.mssys.retail.command.application.command.warehouse.UpdateWarehouseCommand;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.lang.reflect.Method;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = WarehouseCommandController.class)
@Import(GlobalExceptionHandler.class)
class WarehouseCommandControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private WarehouseApplicationService service;

    @Test
    void should_create_and_return_id_when_payload_is_valid() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        when(service.create(any(CreateWarehouseCommand.class))).thenReturn(id);

        String body = """
            {"name":"Central DC","address":"Rua A, 123","city":"São Paulo","state":"SP","country":"Brasil","postalCode":"01000-000","phone":"+551199999999"}
        """;

        // Act + Assert
        mvc.perform(post("/api/commands/warehouses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").value(id.toString()));

        verify(service).create(any(CreateWarehouseCommand.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_return_bad_request_when_create_body_is_malformed_json() throws Exception {
        // Act + Assert
        mvc.perform(post("/api/commands/warehouses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{")) // malformed JSON
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void should_update_and_return_204_when_payload_is_valid() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        String body = """
        {
          "name": "Centro SP - Atualizado",
          "address": "Rua Nova, 456",
          "city": "São Paulo",
          "state": "SP",
          "country": "Brasil",
          "postalCode": "01000-000",
          "phone": "+55 11 98888-1111"
        }""";

        // Act + Assert
        mvc.perform(put("/api/commands/warehouses/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNoContent());

        verify(service).update(eq(id), any(UpdateWarehouseCommand.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_return_bad_request_when_update_body_is_malformed_json() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();

        // Act + Assert
        mvc.perform(put("/api/commands/warehouses/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{")) // malformed JSON
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void should_return_400_when_service_throws_on_update() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        doThrow(new CommandBusinessException("")).when(service).update(eq(id), any(UpdateWarehouseCommand.class));

        String body = """
         {
            "name": "Centro SP - Atualizado",
            "address": "Rua Nova, 456",
            "city": "São Paulo",
            "state": "SP",
            "country": "Brasil",
            "postalCode": "01000-000",
            "phone": "+55 11 98888-1111"
        }
        """;

        // Act + Assert
        mvc.perform(put("/api/commands/warehouses/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").exists());

        verify(service).update(eq(id), any(UpdateWarehouseCommand.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_delete_and_return_204_when_id_is_valid() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();

        // Act + Assert
        mvc.perform(delete("/api/commands/warehouses/{id}", id))
                .andExpect(status().isNoContent());

        ArgumentCaptor<DeleteWarehouseCommand> captor = ArgumentCaptor.forClass(DeleteWarehouseCommand.class);
        verify(service).delete(captor.capture());
        UUID capturedId = extractId(captor.getValue());
        assertThat(capturedId).isEqualTo(id);
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_return_400_when_service_throws_on_delete() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        doThrow(new CommandBusinessException("")).when(service).delete(any(DeleteWarehouseCommand.class));

        // Act + Assert
        mvc.perform(delete("/api/commands/warehouses/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").exists());

        verify(service).delete(any(DeleteWarehouseCommand.class));
        verifyNoMoreInteractions(service);
    }


    private static UUID extractId(Object cmd) {
        if (cmd == null) return null;
        try {
            Method m = cmd.getClass().getMethod("getId");
            Object v = m.invoke(cmd);
            return (UUID) v;
        } catch (Exception ignored) { }
        try {
            Method m = cmd.getClass().getMethod("id");
            Object v = m.invoke(cmd);
            return (UUID) v;
        } catch (Exception ignored) { }
        return null;
    }
}
