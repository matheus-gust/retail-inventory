package com.mssys.retail.query.application.service;

import com.mssys.retail.query.application.ports.out.InventoryViewRepositoryPort;
import com.mssys.retail.query.domain.dto.InventoryBasicDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryQueryServiceTest {

    @Mock
    InventoryViewRepositoryPort repo;

    @InjectMocks
    InventoryQueryService service;

    @Test
    void list_deveDelegarParaRepoComMesmosParametros_ePropagarResultado() {
        String sku = "ABC-123";
        UUID warehouseId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(1, 10);

        Page<InventoryBasicDTO> expected = new PageImpl<>(Collections.emptyList());
        when(repo.list(sku, warehouseId, pageable)).thenReturn(expected);

        Page<InventoryBasicDTO> result = service.list(sku, warehouseId, pageable);

        // captura e valida cada argumento
        ArgumentCaptor<String> skuCap = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<UUID> whCap = ArgumentCaptor.forClass(UUID.class);
        ArgumentCaptor<Pageable> pgCap = ArgumentCaptor.forClass(Pageable.class);

        verify(repo).list(skuCap.capture(), whCap.capture(), pgCap.capture());
        assertThat(skuCap.getValue()).isEqualTo(sku);
        assertThat(whCap.getValue()).isEqualTo(warehouseId);
        assertThat(pgCap.getValue()).isEqualTo(pageable);

        assertThat(result).isSameAs(expected);
    }

    @Test
    void bySkuAndWarehouse_deveDelegarParaRepo_ePropagarOptional() {
        String sku = "ABC-123";
        UUID warehouseId = UUID.randomUUID();

        InventoryBasicDTO dto = mock(InventoryBasicDTO.class);
        when(repo.bySkuAndWarehouse(sku, warehouseId)).thenReturn(Optional.of(dto));

        Optional<InventoryBasicDTO> result = service.bySkuAndWarehouse(sku, warehouseId);

        verify(repo).bySkuAndWarehouse(sku, warehouseId);
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(dto);
    }

    @Test
    void bySkuAndWarehouse_quandoNaoExiste_retornaEmpty() {
        String sku = "NOPE";
        UUID warehouseId = UUID.randomUUID();

        when(repo.bySkuAndWarehouse(sku, warehouseId)).thenReturn(Optional.empty());

        Optional<InventoryBasicDTO> result = service.bySkuAndWarehouse(sku, warehouseId);

        verify(repo).bySkuAndWarehouse(sku, warehouseId);
        assertThat(result).isEmpty();
    }
}
