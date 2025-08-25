package com.mssys.retail.query.api;

import com.mssys.retail.query.application.ports.in.inventory.GetInventoryBySkuAndWarehouseUseCase;
import com.mssys.retail.query.application.ports.in.inventory.ListInventoriesUseCase;
import com.mssys.retail.query.domain.dto.InventoryBasicDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryQueryController.class)
class InventoryQueryControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    ListInventoriesUseCase listUC;

    @MockBean
    GetInventoryBySkuAndWarehouseUseCase getUC;

    @Test
    void list_comFiltrosERetornoVazio_200() throws Exception {
        when(listUC.list(any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        mvc.perform(get("/api/query/inventories")
                        .param("sku", "ABC-123")
                        .param("warehouseId", UUID.randomUUID().toString())
                        .param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void bySkuAndWarehouse_quandoNaoExiste_404() throws Exception {
        when(getUC.bySkuAndWarehouse(anyString(), any(UUID.class)))
                .thenReturn(Optional.empty());

        mvc.perform(get("/api/query/inventories/availability")
                        .param("sku", "NOT-FOUND")
                        .param("warehouseId", UUID.randomUUID().toString()))
                .andExpect(status().isNotFound());
    }
}
