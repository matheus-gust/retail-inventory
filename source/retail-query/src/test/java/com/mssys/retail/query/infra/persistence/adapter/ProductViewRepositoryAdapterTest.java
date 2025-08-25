package com.mssys.retail.query.infra.persistence.adapter;

import com.mssys.retail.query.domain.dto.ProductBasicDTO;
import com.mssys.retail.query.domain.model.ProductView;
import com.mssys.retail.query.infra.mapper.ProductViewManualMapper;
import com.mssys.retail.query.infra.persistence.repository.ProductViewJpa;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductViewRepositoryAdapterTest {

    @Mock ProductViewJpa jpa;
    @Mock ProductViewManualMapper mapper;
    @InjectMocks ProductViewRepositoryAdapter adapter;

    @Test
    void list_deveChamarJpaPageSemFiltros_eMapearViaMapper() {
        var pageable = PageRequest.of(1, 10);

        Page<ProductView> jpaPage = new PageImpl<>(Collections.emptyList());
        Page<ProductBasicDTO> mapped = new PageImpl<>(Collections.emptyList());

        when(jpa.page(null, null, null, null, null, pageable)).thenReturn(jpaPage);
        when(mapper.toPage(jpaPage)).thenReturn(mapped);

        Page<ProductBasicDTO> result = adapter.list(pageable);

        verify(jpa).page(null, null, null, null, null, pageable);
        verify(mapper).toPage(jpaPage);
        assertThat(result).isSameAs(mapped);
    }

    @Test
    void bySku_deveChamarJpaFind_eMapearOptional() {
        String sku = "ABC-123";
        ProductView jpaView = new ProductView();
        ProductBasicDTO dto = mock(ProductBasicDTO.class);

        when(jpa.findBySku(sku)).thenReturn(Optional.of(jpaView));
        when(mapper.toDto(Optional.of(jpaView))).thenReturn(Optional.of(dto));

        Optional<ProductBasicDTO> result = adapter.bySku(sku);

        verify(jpa).findBySku(sku);
        verify(mapper).toDto(Optional.of(jpaView));
        assertThat(result).containsSame(dto);
    }

    @Test
    void bySku_quandoNaoExiste_devePropagarEmpty() {
        when(jpa.findBySku("NOPE")).thenReturn(null);
        //when(mapper.toDto(null)).thenReturn(null);

        Optional<ProductBasicDTO> result = adapter.bySku("NOPE");

        assertThat(result).isEmpty();
    }

    @Test
    void list_quandoJpaLancaExcecao_devePropagar() {
        when(jpa.page(any(), any(), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("boom"));
        assertThatThrownBy(() -> adapter.list(PageRequest.of(0, 5)))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("boom");
    }
}
