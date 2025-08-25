package com.mssys.retail.query.infra.mapper;

import com.mssys.retail.query.domain.dto.InventoryActivityDTO;
import com.mssys.retail.query.domain.model.InventoryActivityView;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class InventoryActivityManualMapperTest {

    InventoryActivityManualMapper mapper = new InventoryActivityManualMapper();

    @Test
    void toDto_quandoNull_retornaNull() {
        assertThat(mapper.toDto(null)).isNull();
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
    void toDto_mapeiaTodosOsCampos() {
        var id = UUID.randomUUID();
        var pid = UUID.randomUUID();
        var wid = UUID.randomUUID();
        var when = LocalDateTime.now();

        InventoryActivityView v = InventoryActivityView.builder()
                .id(id)
                .eventType("STOCK_RESERVED")
                .productId(pid)
                .productSku("ABC-123")
                .warehouseId(wid)
                .deltaAvailable(5)
                .deltaReserved(1)
                .occurredAt(when)
                .build();

        InventoryActivityDTO dto = mapper.toDto(v);

        // acessores record() ou getX()
        assertThat(read(dto, "id")).isEqualTo(id);
        assertThat(read(dto, "eventType")).isEqualTo("STOCK_RESERVED");
        assertThat(read(dto, "productId")).isEqualTo(pid);
        assertThat(read(dto, "productSku")).isEqualTo("ABC-123");
        assertThat(read(dto, "warehouseId")).isEqualTo(wid);
        assertThat(read(dto, "deltaAvailable")).isEqualTo(5);
        assertThat(read(dto, "deltaReserved")).isEqualTo(1);
        assertThat(read(dto, "occurredAt")).isEqualTo(when);
    }

    @Test
    void toPage_mapeiaConteudoPaginado() {
        var v = InventoryActivityView.builder().id(UUID.randomUUID()).build();
        Page<InventoryActivityView> page = new PageImpl<>(List.of(v), PageRequest.of(1, 10), 42);
        Page<InventoryActivityDTO> mapped = mapper.toPage(page);

        assertThat(mapped.getTotalElements()).isEqualTo(42);
        assertThat(mapped.getNumber()).isEqualTo(1);
        assertThat(mapped.getSize()).isEqualTo(10);
        assertThat(mapped.getContent()).hasSize(1);
        assertThat(read(mapped.getContent().get(0), "id")).isEqualTo(v.getId());
    }

    // helper: tenta record accessor (field()) e depois getter (getField)
    private Object read(Object bean, String name) {
        try {
            return bean.getClass().getMethod(name).invoke(bean);
        } catch (Exception ignore) {
        }
        try {
            String m = "get" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
            return bean.getClass().getMethod(m).invoke(bean);
        } catch (Exception e) {
            throw new AssertionError("Não foi possível ler propriedade '" + name + "' de " + bean.getClass(), e);
        }
    }
}
