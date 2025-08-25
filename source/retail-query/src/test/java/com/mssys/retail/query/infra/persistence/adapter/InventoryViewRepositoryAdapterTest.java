package com.mssys.retail.query.infra.persistence.adapter;

import com.mssys.retail.query.domain.dto.InventoryBasicDTO;
import com.mssys.retail.query.domain.model.InventoryView;
import com.mssys.retail.query.infra.mapper.InventoryViewManualMapper;
import com.mssys.retail.query.infra.persistence.repository.InventoryViewJpa;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryViewRepositoryAdapterTest {

    @Mock InventoryViewJpa jpa;
    @Mock InventoryViewManualMapper mapper;
    @InjectMocks InventoryViewRepositoryAdapter adapter;

    @Test
    void list_deveChamarJpaPageComFiltros_eMapearViaMapper() {
        String sku = "SKU-1";
        UUID wid = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 20);

        Page<InventoryView> jpaPage = new PageImpl<>(Collections.emptyList());
        Page<InventoryBasicDTO> mapped = new PageImpl<>(Collections.emptyList());

        when(jpa.page(sku, wid, pageable)).thenReturn(jpaPage);
        when(mapper.toPage(jpaPage)).thenReturn(mapped);

        Page<InventoryBasicDTO> result = adapter.list(sku, wid, pageable);

        verify(jpa).page(sku, wid, pageable);
        verify(mapper).toPage(jpaPage);
        assertThat(result).isSameAs(mapped);
    }

    @Test
    void bySkuAndWarehouse_deveChamarJpaFind_eMapearOptional() {
        String sku = "SKU-9";
        UUID wid = UUID.randomUUID();

        // a view “crua” que o JPA embrulha em Optional
        InventoryView jpaView = new InventoryView();
        InventoryBasicDTO dto = mock(InventoryBasicDTO.class);

        // JPA retorna Optional
        when(jpa.findBySkuAndWarehouse(sku, wid)).thenReturn(Optional.of(jpaView));
        // Mapper recebe Optional também
        when(mapper.toDto(Optional.of(jpaView))).thenReturn(Optional.of(dto));

        Optional<InventoryBasicDTO> result = adapter.bySkuAndWarehouse(sku, wid);

        verify(jpa).findBySkuAndWarehouse(sku, wid);
        verify(mapper).toDto(Optional.of(jpaView));
        assertThat(result).containsSame(dto);
    }


    @Test
    void bySkuAndWarehouse_quandoMapperRetornaEmpty_devePropagarEmpty() {
        when(jpa.findBySkuAndWarehouse(anyString(), any(UUID.class))).thenReturn(null);
        //when(mapper.toDto(null)).thenReturn(Optional.empty());

        Optional<InventoryBasicDTO> result = adapter.bySkuAndWarehouse("X", UUID.randomUUID());

        assertThat(result).isEmpty();
    }

    @Test
    void list_quandoJpaOuMapperLancaExcecao_devePropagar() {
        when(jpa.page(any(), any(), any())).thenThrow(new IllegalStateException("err"));
        assertThatThrownBy(() -> adapter.list("s", UUID.randomUUID(), PageRequest.of(0,1)))
                .isInstanceOf(IllegalStateException.class);
    }
}
