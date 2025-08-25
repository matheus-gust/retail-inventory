package com.mssys.retail.query.infra.mapper;

import com.mssys.retail.query.domain.dto.WarehouseBasicDTO;
import com.mssys.retail.query.domain.model.WarehouseView;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class WarehouseViewManualMapperTest {

    WarehouseViewManualMapper mapper = new WarehouseViewManualMapper();

    @Test
    void toDtoOptional_quandoNull_retornaEmpty() {
        assertThat(mapper.toDto((Optional<WarehouseView>) null)).isEmpty();
    }

    @Test
    void toDtos_quandoNull_retornaListaVazia() {
        assertThat(mapper.toDtos(null)).isEmpty();
    }

    @Test
    void toPage_quandoNull_retornaPageVazia() {
        assertThat(mapper.toPage(null)).isEqualTo(Page.empty());
    }

    @Test
    void toDto_mapeiaCamposBasicos() {
        var v = WarehouseView.builder()
                .id(UUID.randomUUID())
                .name("Nome")
                .address("Rua A")
                .city("SP")
                .state("SP")
                .country("BR")
                .postalCode("00000")
                .phone("9999")
                .build();

        WarehouseBasicDTO dto = mapper.toDto(v);

        assertThat(read(dto, "id")).isEqualTo(v.getId());
        assertThat(read(dto, "name")).isEqualTo("Nome");
        assertThat(read(dto, "address")).isEqualTo("Rua A");
        assertThat(read(dto, "city")).isEqualTo("SP");
        assertThat(read(dto, "state")).isEqualTo("SP");
        assertThat(read(dto, "country")).isEqualTo("BR");
        assertThat(read(dto, "postalCode")).isEqualTo("00000");
        assertThat(read(dto, "phone")).isEqualTo("9999");
    }

    @Test
    void toDtoOptional_quandoPresent_mapeia() {
        var v = WarehouseView.builder().name("X").build();
        var opt = mapper.toDto(Optional.of(v));
        assertThat(opt).isPresent();
        assertThat(read(opt.get(), "name")).isEqualTo("X");
    }

    @Test
    void toPage_mapeiaConteudoPaginado() {
        var v = WarehouseView.builder().name("Y").build();
        var page = new PageImpl<>(List.of(v), PageRequest.of(1, 2), 10);
        Page<WarehouseBasicDTO> mapped = mapper.toPage(page);

        assertThat(mapped.getNumber()).isEqualTo(1);
        assertThat(mapped.getSize()).isEqualTo(2);
        assertThat(mapped.getTotalElements()).isEqualTo(10);
        assertThat(read(mapped.getContent().get(0), "name")).isEqualTo("Y");
    }

    private Object read(Object bean, String name) {
        try { return bean.getClass().getMethod(name).invoke(bean); } catch (Exception ignore) {}
        try {
            String m = "get" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
            return bean.getClass().getMethod(m).invoke(bean);
        } catch (Exception e) {
            throw new AssertionError("Não foi possível ler '" + name + "' de " + bean.getClass(), e);
        }
    }
}
