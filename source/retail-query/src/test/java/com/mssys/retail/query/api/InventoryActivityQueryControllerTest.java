package com.mssys.retail.query.api;

import com.mssys.retail.query.application.ports.in.ListInventoryActivityUseCase;
import com.mssys.retail.query.domain.dto.InventoryActivityDTO;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryActivityQueryController.class)
class InventoryActivityQueryControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    ListInventoryActivityUseCase useCase;

    @Test
    void list_comFiltrosEPageable_delegaParaUseCaseERetorna200() throws Exception {
        // Arrange
        UUID warehouseId = UUID.randomUUID();
        String sku = "ABC-123";
        String eventType = "InventoryAdjusted";
        String fromIso = "2025-08-20T10:15:30";
        String toIso   = "2025-08-22T18:00:00";

        when(useCase.list(any(), any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Act + Assert
        mvc.perform(get("/api/query/inventories/activity")
                        .param("sku", sku)
                        .param("warehouseId", warehouseId.toString())
                        .param("eventType", eventType)
                        .param("from", fromIso)
                        .param("to", toIso)
                        .param("page", "2")
                        .param("size", "5")
                        .param("sort", "timestamp,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(0));

        // Verifica delegação + parâmetros parseados
        ArgumentCaptor<String> skuCap = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<UUID> whCap = ArgumentCaptor.forClass(UUID.class);
        ArgumentCaptor<String> evtCap = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<LocalDateTime> fromCap = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> toCap = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<Pageable> pgCap = ArgumentCaptor.forClass(Pageable.class);

        verify(useCase, times(1))
                .list(skuCap.capture(), whCap.capture(), evtCap.capture(), fromCap.capture(), toCap.capture(), pgCap.capture());

        assertThat(skuCap.getValue()).isEqualTo(sku);
        assertThat(whCap.getValue()).isEqualTo(warehouseId);
        assertThat(evtCap.getValue()).isEqualTo(eventType);
        assertThat(fromCap.getValue()).isEqualTo(LocalDateTime.parse(fromIso));
        assertThat(toCap.getValue()).isEqualTo(LocalDateTime.parse(toIso));

        Pageable p = pgCap.getValue();
        assertThat(p.getPageNumber()).isEqualTo(2);
        assertThat(p.getPageSize()).isEqualTo(5);
        assertThat(p.getSort().toString()).contains("timestamp: DESC");
    }

    @Test
    void list_semFiltros_retorna200EListaVazia() throws Exception {
        when(useCase.list(any(), any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(Page.empty());

        mvc.perform(get("/api/query/inventories/activity"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
    }
}
