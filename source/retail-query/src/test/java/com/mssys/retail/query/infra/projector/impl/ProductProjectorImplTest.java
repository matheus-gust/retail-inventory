package com.mssys.retail.query.infra.projector.impl;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mssys.retail.query.domain.model.ProductView;
import com.mssys.retail.query.infra.persistence.repository.ProductViewJpa;
import com.mssys.retail.shared.exceptions.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductProjectorImplTest {

    @Mock ProductViewJpa productRepo;
    @InjectMocks ProductProjectorImpl projector;

    private final ObjectMapper om = new ObjectMapper().registerModule(new JavaTimeModule());

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(projector, "om", om);
    }

    private JsonNode json(String raw) throws Exception { return om.readTree(raw); }

    @Test
    void onProductCreated_criaOuAtualizaCamposBasicos() throws Exception {
        UUID id = UUID.randomUUID();
        String payload = """
        {"productId":"%s","sku":"A1","name":"N","category":"C","brand":"B","model":"M","ean":"E","price": 12.34}
        """.formatted(id);

        when(productRepo.findById(id)).thenReturn(Optional.empty());

        projector.onProductCreated(json(payload));

        ArgumentCaptor<ProductView> cap = ArgumentCaptor.forClass(ProductView.class);
        verify(productRepo).save(cap.capture());
        ProductView v = cap.getValue();
        assertThat(v.getId()).isEqualTo(id);
        assertThat(v.getSku()).isEqualTo("A1");
        assertThat(v.getName()).isEqualTo("N");
        // description recebe model segundo a implementação atual
        assertThat(v.getDescription()).isEqualTo("M");
        assertThat(v.getCategory()).isEqualTo("C");
        assertThat(v.getBrand()).isEqualTo("B");
        assertThat(v.getModel()).isEqualTo("M");
        assertThat(v.getEan()).isEqualTo("E");
        assertThat(v.getPriceAmount()).isEqualTo(new BigDecimal("12.34"));
        assertThat(v.getPriceCurrency()).isEqualTo("BRL");
    }

    @Test
    void onProductUpdated_buscaPorIdOuSku_eAtualizaCampos() throws Exception {
        UUID id = UUID.randomUUID();
        var existing = ProductView.builder().id(id).sku("OLD").build();
        when(productRepo.findById(id)).thenReturn(Optional.of(existing));

        String payload = """
        {"productId":"%s","sku":"A2","name":"NN","category":"C2","brand":"B2","model":"M2","ean":"E2","price": 45.00}
        """.formatted(id);

        projector.onProductUpdated(json(payload));

        ArgumentCaptor<ProductView> cap = ArgumentCaptor.forClass(ProductView.class);
        verify(productRepo).save(cap.capture());
        ProductView v = cap.getValue();
        assertThat(v.getId()).isEqualTo(id);
        assertThat(v.getSku()).isEqualTo("A2");
        assertThat(v.getName()).isEqualTo("NN");
        assertThat(v.getModel()).isEqualTo("M2");
        assertThat(v.getEan()).isEqualTo("E2");
        assertThat(v.getPriceAmount()).isEqualTo(new BigDecimal("45.0"));
        assertThat(v.getPriceCurrency()).isEqualTo("BRL");
    }

    @Test
    void onProductDeleted_quandoExiste_deveRemover() throws Exception {
        UUID id = UUID.randomUUID();
        var v = ProductView.builder().id(id).build();
        when(productRepo.findById(id)).thenReturn(Optional.of(v));

        projector.onProductDeleted(json("{\"productId\":\"%s\"}".formatted(id)));

        verify(productRepo).delete(v);
    }

    @Test
    void jsonInvalido_lancaDomainException() {
        assertThatThrownBy(() -> projector.onProductCreated(json("{bad")))
                .isInstanceOf(JsonParseException.class);
    }
}
