package com.mssys.retail.query.infra.projector.impl;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mssys.retail.query.domain.model.WarehouseView;
import com.mssys.retail.query.infra.persistence.repository.WarehouseViewJpa;
import com.mssys.retail.shared.exceptions.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WarehouseProjectorImplTest {

    @Mock WarehouseViewJpa warehouseRepo;
    @InjectMocks WarehouseProjectorImpl projector;

    private final ObjectMapper om = new ObjectMapper();

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(projector, "om", om);
    }

    private JsonNode json(String raw) throws Exception { return om.readTree(raw); }

    @Test
    void onWarehouseCreated_criaOuAtualizaCampos() throws Exception {
        UUID id = UUID.randomUUID();
        when(warehouseRepo.findById(id)).thenReturn(Optional.empty());

        String payload = """
        {"warehouseId":"%s","name":"Nome","street":"Rua","city":"Cidade","state":"SP","country":"BR","postalCode":"12345","phone":"9999"}
        """.formatted(id);

        projector.onWarehouseCreated(json(payload));

        ArgumentCaptor<WarehouseView> cap = ArgumentCaptor.forClass(WarehouseView.class);
        verify(warehouseRepo).save(cap.capture());
        WarehouseView v = cap.getValue();
        assertThat(v.getId()).isEqualTo(id);
        assertThat(v.getName()).isEqualTo("Nome");
        assertThat(v.getAddress()).isEqualTo("Rua");
        assertThat(v.getCity()).isEqualTo("Cidade");
        assertThat(v.getState()).isEqualTo("SP");
        assertThat(v.getCountry()).isEqualTo("BR");
        assertThat(v.getPostalCode()).isEqualTo("12345");
        assertThat(v.getPhone()).isEqualTo("9999");
    }

    @Test
    void onWarehouseUpdated_atualizaSempre_criandoSeNaoExistir() throws Exception {
        UUID id = UUID.randomUUID();
        when(warehouseRepo.findById(id)).thenReturn(Optional.empty());

        String payload = """
        {"warehouseId":"%s","name":"N2","street":"Rua2","city":"C2","state":"RJ","country":"BR","postalCode":"54321","phone":"8888"}
        """.formatted(id);

        projector.onWarehouseUpdated(json(payload));

        ArgumentCaptor<WarehouseView> cap = ArgumentCaptor.forClass(WarehouseView.class);
        verify(warehouseRepo).save(cap.capture());
        WarehouseView v = cap.getValue();
        assertThat(v.getName()).isEqualTo("N2");
        assertThat(v.getAddress()).isEqualTo("Rua2");
    }

    @Test
    void onWarehouseDeleted_quandoExiste_remove() throws Exception {
        UUID id = UUID.randomUUID();
        var v = WarehouseView.builder().id(id).build();
        when(warehouseRepo.findById(id)).thenReturn(Optional.of(v));

        projector.onWarehouseDeleted(json("{\"warehouseId\":\"%s\"}".formatted(id)));

        verify(warehouseRepo).delete(v);
    }

    @Test
    void jsonInvalido_lancaDomainException() {
        assertThatThrownBy(() -> projector.onWarehouseCreated(json("{bad")))
                .isInstanceOf(JsonParseException.class);
    }
}
