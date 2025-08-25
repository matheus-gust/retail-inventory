package com.mssys.retail.query.infra.persistence.adapter;

import com.mssys.retail.query.domain.dto.WarehouseBasicDTO;
import com.mssys.retail.query.domain.model.WarehouseView;
import com.mssys.retail.query.infra.mapper.WarehouseViewManualMapper;
import com.mssys.retail.query.infra.persistence.repository.WarehouseViewJpa;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WarehouseViewRepositoryAdapterTest {

    @Mock WarehouseViewJpa jpa;
    @Mock WarehouseViewManualMapper mapper;
    @InjectMocks WarehouseViewRepositoryAdapter adapter;

    @Test
    void list_deveChamarJpaPageExplicit_eMapearViaMapper() {
        var pageable = PageRequest.of(0, 15);

        Page<WarehouseView> jpaPage = new PageImpl<>(Collections.emptyList());
        Page<WarehouseBasicDTO> mapped = new PageImpl<>(Collections.emptyList());

        when(jpa.pageExplicit(null, null, null, pageable)).thenReturn(jpaPage);
        when(mapper.toPage(jpaPage)).thenReturn(mapped);

        Page<WarehouseBasicDTO> result = adapter.list(pageable);

        verify(jpa).pageExplicit(null, null, null, pageable);
        verify(mapper).toPage(jpaPage);
        assertThat(result).isSameAs(mapped);
    }

    @Test
    void byId_deveChamarJpaByIdExplicit_eMapearOptional() {
        UUID id = UUID.randomUUID();
        WarehouseView jpaView = new WarehouseView();
        WarehouseBasicDTO dto = mock(WarehouseBasicDTO.class);

        when(jpa.byIdExplicit(id)).thenReturn(Optional.of(jpaView));
        when(mapper.toDto(Optional.of(jpaView))).thenReturn(Optional.of(dto));

        Optional<WarehouseBasicDTO> result = adapter.byId(id);

        verify(jpa).byIdExplicit(id);
        verify(mapper).toDto(Optional.of(jpaView));
        assertThat(result).containsSame(dto);
    }

    @Test
    void byId_quandoNaoExiste_devePropagarEmpty() {
        UUID id = UUID.randomUUID();
        when(jpa.byIdExplicit(id)).thenReturn(null);
        //when(mapper.toDto(null)).thenReturn(Optional.empty());

        Optional<WarehouseBasicDTO> result = adapter.byId(id);

        assertThat(result).isEmpty();
    }

    @Test
    void list_quandoMapperLancaExcecao_devePropagar() {
        when(jpa.pageExplicit(any(), any(), any(), any())).thenReturn(new PageImpl<>(Collections.emptyList()));
        when(mapper.toPage(any())).thenThrow(new IllegalArgumentException("map err"));

        assertThatThrownBy(() -> adapter.list(PageRequest.of(0, 1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("map err");
    }
}
