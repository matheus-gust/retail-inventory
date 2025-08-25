package com.mssys.retail.query.application;

import com.mssys.retail.query.application.ports.out.InventoryActivityRepositoryPort;
import com.mssys.retail.query.application.service.InventoryActivityService;
import com.mssys.retail.query.domain.dto.InventoryActivityDTO;
import com.mssys.retail.query.infra.mapper.InventoryActivityManualMapper;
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

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryActivityServiceTest {

    @Mock
    InventoryActivityRepositoryPort repo;

    @Mock
    InventoryActivityManualMapper mapper;

    @InjectMocks
    InventoryActivityService service;

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void list_comFiltros_deveDelegarAoRepo_eMapearResultado() {
        // Arrange
        String sku = "ABC-123";
        UUID warehouseId = UUID.randomUUID();
        String eventType = "InventoryAdjusted";
        LocalDateTime from = LocalDateTime.parse("2025-08-20T10:00:00");
        LocalDateTime to   = LocalDateTime.parse("2025-08-22T18:00:00");
        Pageable pageable = PageRequest.of(2, 5);

        Page repoPage = mock(Page.class); // tipo desconhecido da view -> mock cru
        Page<InventoryActivityDTO> expected = new PageImpl<>(Collections.emptyList());

        when(repo.list(eq(sku), eq(warehouseId), eq(eventType), eq(from), eq(to), eq(pageable)))
                .thenReturn(repoPage);
        when(mapper.toPage(repoPage)).thenReturn(expected);

        // Act
        Page<InventoryActivityDTO> result = service.list(sku, warehouseId, eventType, from, to, pageable);

        // Assert: delegação ao repo com os MESMOS argumentos
        verify(repo, times(1)).list(eq(sku), eq(warehouseId), eq(eventType), eq(from), eq(to), eq(pageable));

        // Assert: mapeamento via mapper e propagação do retorno
        verify(mapper, times(1)).toPage(repoPage);
        assertThat(result).isSameAs(expected);
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void list_comFiltrosNulos_devePassarNulosAoRepo_eMapear() {
        // Arrange
        String sku = null;
        UUID warehouseId = null;
        String eventType = null;
        LocalDateTime from = null;
        LocalDateTime to = null;
        Pageable pageable = PageRequest.of(0, 10);

        Page repoPage = mock(Page.class);
        Page<InventoryActivityDTO> expected = new PageImpl<>(Collections.emptyList());

        when(repo.list(isNull(), isNull(), isNull(), isNull(), isNull(), eq(pageable)))
                .thenReturn(repoPage);
        when(mapper.toPage(repoPage)).thenReturn(expected);

        // Act
        Page<InventoryActivityDTO> result = service.list(sku, warehouseId, eventType, from, to, pageable);

        // Assert
        verify(repo).list(isNull(), isNull(), isNull(), isNull(), isNull(), eq(pageable));
        verify(mapper).toPage(repoPage);
        assertThat(result).isSameAs(expected);
    }
}
