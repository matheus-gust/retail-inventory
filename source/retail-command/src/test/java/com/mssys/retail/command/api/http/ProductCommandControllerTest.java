package com.mssys.retail.command.api.http;

import com.mssys.retail.command.api.ports.in.ProductApplicationService;
import com.mssys.retail.command.application.CommandBusinessException;
import com.mssys.retail.command.application.command.product.CreateProductCommand;
import com.mssys.retail.command.application.command.product.DeleteProductCommand;
import com.mssys.retail.command.application.command.product.UpdateProductCommand;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.lang.reflect.Method;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ProductCommandController.class)
@Import(GlobalExceptionHandler.class)
class ProductCommandControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private ProductApplicationService service;

    @Test
    void should_create_and_return_id_when_payload_is_valid() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        when(service.create(any(CreateProductCommand.class))).thenReturn(id);

        String body = """
                  {"sku":"SKU-ABC123","name":"Sample Product","description":"Any desc","category":"ELEC","price":199.90,"brand":"ACME","model":"M1","ean":"7891234567895"}
                """;

        // Act + Assert
        mvc.perform(post("/api/commands/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").value(id.toString()));

        verify(service).create(any(CreateProductCommand.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_return_bad_request_when_create_body_is_malformed_json() throws Exception {
        // Act + Assert
        mvc.perform(post("/api/commands/products")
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
                  "sku": "SKU123",
                  "name": "Notebook Gamer Atualizado",
                  "description": "Notebook atualizado",
                  "category": "Eletrônicos",
                  "price": 6499.90,
                  "brand": "Sansumg",
                  "model": "Alienware X16",
                  "ean": "7891234567890"
                }                """;

        // Act + Assert
        mvc.perform(put("/api/commands/products/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNoContent());

        verify(service).update(eq(id), any(UpdateProductCommand.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_return_bad_request_when_update_body_is_malformed_json() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();

        // Act + Assert
        mvc.perform(put("/api/commands/products/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{")) // malformed JSON
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void should_return_400_when_service_throws_on_update() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        doThrow(new CommandBusinessException("")).when(service).update(eq(id), any(UpdateProductCommand.class));

        String body = """
                  {
                    "sku": "SKU123",
                    "name": "Notebook Gamer Atualizado",
                    "description": "Notebook atualizado",
                    "category": "Eletrônicos",
                    "price": 6499.90,
                    "brand": "Sansumg",
                    "model": "Alienware X16",
                    "ean": "7891234567890"
                  }
                """;

        // Act + Assert
        mvc.perform(put("/api/commands/products/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").exists());

        verify(service).update(eq(id), any(UpdateProductCommand.class));
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_delete_and_return_204_when_id_is_valid() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();

        // Act + Assert
        mvc.perform(delete("/api/commands/products/{id}", id))
                .andExpect(status().isNoContent());

        ArgumentCaptor<DeleteProductCommand> captor = ArgumentCaptor.forClass(DeleteProductCommand.class);
        verify(service).delete(captor.capture());
        UUID capturedId = extractId(captor.getValue());
        assertThat(capturedId).isEqualTo(id);
        verifyNoMoreInteractions(service);
    }

    @Test
    void should_return_400_when_service_throws_on_delete() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        doThrow(new CommandBusinessException("cannot delete")).when(service).delete(any(DeleteProductCommand.class));

        // Act + Assert
        mvc.perform(delete("/api/commands/products/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").exists());

        verify(service).delete(any(DeleteProductCommand.class));
        verifyNoMoreInteractions(service);
    }

    private static UUID extractId(Object cmd) {
        if (cmd == null) return null;
        try {
            Method m = cmd.getClass().getMethod("getId");
            Object v = m.invoke(cmd);
            return (UUID) v;
        } catch (Exception ignored) {
        }
        try {
            Method m = cmd.getClass().getMethod("id");
            Object v = m.invoke(cmd);
            return (UUID) v;
        } catch (Exception ignored) {
        }
        return null;
    }
}