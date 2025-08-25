package com.mssys.retail.query.infra.persistence.adapter;

import com.mssys.retail.query.domain.model.InventoryActivityView;
import com.mssys.retail.query.infra.persistence.repository.InventoryActivityJpa;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryActivityRepositoryAdapterTest {

    @Mock InventoryActivityJpa jpa;
    @InjectMocks InventoryActivityRepositoryAdapter adapter;

    @Test
    void list_deveDelegarParaJpaComMesmosParametros_ePropagarPage() {
        String sku = "ABC-123";
        UUID warehouseId = UUID.randomUUID();
        String event = "InventoryAdjusted";
        LocalDateTime from = LocalDateTime.parse("2025-08-20T10:00:00");
        LocalDateTime to   = LocalDateTime.parse("2025-08-22T18:00:00");
        Pageable pageable = PageRequest.of(1, 5);

        Page<InventoryActivityView> expected = new PageImpl<>(Collections.emptyList());

        when(jpa.list(sku, warehouseId, event, from, to, pageable)).thenReturn(expected);

        Page<InventoryActivityView> result = adapter.list(sku, warehouseId, event, from, to, pageable);

        verify(jpa, times(1)).list(sku, warehouseId, event, from, to, pageable);
        assertThat(result).isSameAs(expected);
    }

    @Test
    void list_quandoJpaLancaExcecao_devePropagar() {
        when(jpa.list(any(), any(), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("boom"));

        assertThatThrownBy(() -> adapter.list(null, null, null, null, null, PageRequest.of(0,10)))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("boom");
    }
}
