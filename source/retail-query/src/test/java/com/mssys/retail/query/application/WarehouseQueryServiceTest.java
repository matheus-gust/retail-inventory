package com.mssys.retail.query.application.service;

import com.mssys.retail.query.application.ports.out.WarehouseViewRepositoryPort;
import com.mssys.retail.query.domain.dto.WarehouseBasicDTO;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WarehouseQueryServiceTest {

    @Mock
    WarehouseViewRepositoryPort repo;

    @InjectMocks
    WarehouseQueryService service;

    @Test
    void list_deveDelegarParaRepoComMesmoPageable_ePropagarResultado() {
        Pageable pageable = PageRequest.of(2, 5);
        Page<WarehouseBasicDTO> expected = new PageImpl<>(Collections.emptyList());

        when(repo.list(any(Pageable.class))).thenReturn(expected);

        Page<WarehouseBasicDTO> result = service.list(pageable);

        // verifica delegação e argumentos
        ArgumentCaptor<Pageable> cap = ArgumentCaptor.forClass(Pageable.class);
        verify(repo, times(1)).list(cap.capture());
        assertThat(cap.getValue()).isEqualTo(pageable);

        // verifica retorno propagado
        assertThat(result).isSameAs(expected);
    }

    @Test
    void byId_deveDelegarParaRepoComMesmoId_ePropagarOptional() {
        UUID id = UUID.randomUUID();
        WarehouseBasicDTO dto = mock(WarehouseBasicDTO.class);
        Optional<WarehouseBasicDTO> expected = Optional.of(dto);

        when(repo.byId(id)).thenReturn(expected);

        Optional<WarehouseBasicDTO> result = service.byId(id);

        verify(repo, times(1)).byId(id);
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(dto);
    }

    @Test
    void byId_quandoNaoExiste_deveRetornarOptionalEmpty() {
        UUID id = UUID.randomUUID();
        when(repo.byId(id)).thenReturn(Optional.empty());

        Optional<WarehouseBasicDTO> result = service.byId(id);

        verify(repo).byId(id);
        assertThat(result).isEmpty();
    }
}
