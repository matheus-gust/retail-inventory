package com.mssys.retail.query.api;

import com.mssys.retail.query.application.ports.in.product.GetProductBySkuUseCase;
import com.mssys.retail.query.application.ports.in.product.ListProductsUseCase;
import com.mssys.retail.query.domain.dto.ProductBasicDTO;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductQueryController.class)
class ProductQueryControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    ListProductsUseCase listUC;

    @MockBean
    GetProductBySkuUseCase getUC;

    @Test
    void list_produtos_paginadoVazio_200() throws Exception {
        when(listUC.list(any(Pageable.class))).thenReturn(new PageImpl<>(Collections.emptyList()));

        mvc.perform(get("/api/query/products").param("page", "0").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void bySku_quandoNaoExiste_404() throws Exception {
        when(getUC.bySku(any())).thenReturn(Optional.empty());

        mvc.perform(get("/api/query/products/NOPE"))
                .andExpect(status().isNotFound());
    }
}
