package com.mssys.retail.query.api;

import com.mssys.retail.query.application.ports.in.warehouse.GetWarehouseUseCase;
import com.mssys.retail.query.application.ports.in.warehouse.ListWarehousesUseCase;
import com.mssys.retail.query.domain.dto.WarehouseBasicDTO;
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

@WebMvcTest(WarehouseQueryController.class)
class WarehouseQueryControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    ListWarehousesUseCase listUC;

    @MockBean
    GetWarehouseUseCase getUC;

    @Test
    void list_warehouses_paginadoVazio_200() throws Exception {
        when(listUC.list(any(Pageable.class))).thenReturn(new PageImpl<>(Collections.emptyList()));

        mvc.perform(get("/api/query/warehouses").param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void byId_quandoNaoExiste_404() throws Exception {
        when(getUC.byId(any(UUID.class))).thenReturn(Optional.empty());

        mvc.perform(get("/api/query/warehouses/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
