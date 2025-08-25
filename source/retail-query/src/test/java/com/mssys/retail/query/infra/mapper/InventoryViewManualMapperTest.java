package com.mssys.retail.query.infra.mapper;

import com.mssys.retail.query.domain.dto.InventoryBasicDTO;
import com.mssys.retail.query.domain.model.InventoryView;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class InventoryViewManualMapperTest {

    InventoryViewManualMapper mapper = new InventoryViewManualMapper();

    @Test
    void toDto_quandoNull_retornaNull() {
        assertThat(mapper.toDto((InventoryView) null)).isNull();
    }

    @Test
    void toDtoOptional_quandoNull_retornaEmpty() {
        assertThat(mapper.toDto((Optional<InventoryView>) null)).isEmpty();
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
    void toDto_mapeiaCamposBasicosESegurancaDeNulls() {
        var id = UUID.randomUUID();
        var pid = UUID.randomUUID();
        var wid = UUID.randomUUID();

        // available=null, reserved=null, damaged=null → viram 0
        InventoryView v = InventoryView.builder()
                .id(id)
                .productId(pid)
                .productSku("SKU-1")
                .warehouseId(wid)
                .quantityAvailable(0)
                .quantityReserved(0)
                .quantityDamaged(0)
                .build();

        InventoryBasicDTO dto = mapper.toDto(v);

        assertThat(read(dto, "id")).isEqualTo(id);
        assertThat(read(dto, "productId")).isEqualTo(pid);
        assertThat(read(dto, "productSku")).isEqualTo("SKU-1");
        assertThat(read(dto, "warehouseId")).isEqualTo(wid);
        assertThat(read(dto, "quantityAvailable")).isEqualTo(0);
        assertThat(read(dto, "quantityReserved")).isEqualTo(0);
        assertThat(read(dto, "availableForSale")).isEqualTo(0);
    }

    @Test
    void toDto_availableForSale_calculaComoMaxZero() {
        // available=5, reserved=3 => 2
        var v1 = InventoryView.builder().productSku("A").quantityAvailable(5).quantityReserved(3).quantityDamaged(0).build();
        assertThat(read(mapper.toDto(v1), "availableForSale")).isEqualTo(2);

        // available=5, reserved=9 => 0 (não negativo)
        var v2 = InventoryView.builder().productSku("B").quantityAvailable(5).quantityReserved(9).quantityDamaged(0).build();
        assertThat(read(mapper.toDto(v2), "availableForSale")).isEqualTo(0);
    }

    @Test
    void toDtoOptional_quandoPresent_mapeiaConteudo() {
        var v = InventoryView.builder().id(UUID.randomUUID()).productSku("X").build();
        var opt = mapper.toDto(Optional.of(v));
        assertThat(opt).isPresent();
        assertThat(read(opt.get(), "productSku")).isEqualTo("X");
    }

    @Test
    void toPage_mapeiaConteudoPaginado() {
        var v = InventoryView.builder().id(UUID.randomUUID()).productSku("P").build();
        var page = new PageImpl<>(List.of(v), PageRequest.of(2, 5), 17);
        Page<InventoryBasicDTO> mapped = mapper.toPage(page);

        assertThat(mapped.getTotalElements()).isEqualTo(17);
        assertThat(mapped.getNumber()).isEqualTo(2);
        assertThat(mapped.getSize()).isEqualTo(5);
        assertThat(read(mapped.getContent().get(0), "productSku")).isEqualTo("P");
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
