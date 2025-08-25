package com.mssys.retail.query.application.service;

import com.mssys.retail.query.application.ports.out.ProductViewRepositoryPort;
import com.mssys.retail.query.domain.dto.ProductBasicDTO;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductQueryServiceTest {

    @Mock
    ProductViewRepositoryPort repo;

    @InjectMocks
    ProductQueryService service;

    @Test
    void list_deveDelegarParaRepoComMesmoPageable_ePropagarResultado() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<ProductBasicDTO> expected = new PageImpl<>(Collections.emptyList());

        when(repo.list(any(Pageable.class))).thenReturn(expected);

        Page<ProductBasicDTO> result = service.list(pageable);

        ArgumentCaptor<Pageable> cap = ArgumentCaptor.forClass(Pageable.class);
        verify(repo).list(cap.capture());
        assertThat(cap.getValue()).isEqualTo(pageable);
        assertThat(result).isSameAs(expected);
    }

    @Test
    void bySku_deveDelegarParaRepoComMesmoSku_ePropagarOptional() {
        String sku = "ABC-123";
        ProductBasicDTO dto = mock(ProductBasicDTO.class);
        when(repo.bySku(sku)).thenReturn(Optional.of(dto));

        Optional<ProductBasicDTO> result = service.bySku(sku);

        verify(repo).bySku(sku);
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(dto);
    }

    @Test
    void bySku_quandoNaoExiste_deveRetornarOptionalEmpty() {
        when(repo.bySku("NOPE")).thenReturn(Optional.empty());

        Optional<ProductBasicDTO> result = service.bySku("NOPE");

        verify(repo).bySku("NOPE");
        assertThat(result).isEmpty();
    }
}
