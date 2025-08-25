package com.mssys.retail.query.infra.mapper;

import com.mssys.retail.query.domain.dto.ProductBasicDTO;
import com.mssys.retail.query.domain.model.ProductView;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ProductViewManualMapperTest {

    ProductViewManualMapper mapper = new ProductViewManualMapper();

    @Test
    void toDtoOptional_quandoNull_retornaEmpty() {
        assertThat(mapper.toDto((Optional<ProductView>) null)).isEmpty();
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
        var v = ProductView.builder()
                .id(UUID.randomUUID())
                .sku("S-1")
                .name("Name")
                .category("Cat")
                .brand("Brand")
                .priceAmount(new BigDecimal("9.90"))
                .priceCurrency("BRL")
                .build();

        ProductBasicDTO dto = mapper.toDto(v);

        assertThat(read(dto, "id")).isEqualTo(v.getId());
        assertThat(read(dto, "sku")).isEqualTo("S-1");
        assertThat(read(dto, "name")).isEqualTo("Name");
        assertThat(read(dto, "category")).isEqualTo("Cat");
        assertThat(read(dto, "brand")).isEqualTo("Brand");
        assertThat(read(dto, "priceAmount")).isEqualTo(new BigDecimal("9.90"));
        assertThat(read(dto, "priceCurrency")).isEqualTo("BRL");
    }

    @Test
    void toDtoOptional_quandoPresent_mapeia() {
        var v = ProductView.builder().sku("XYZ").build();
        var opt = mapper.toDto(Optional.of(v));
        assertThat(opt).isPresent();
        assertThat(read(opt.get(), "sku")).isEqualTo("XYZ");
    }

    @Test
    void toPage_mapeiaConteudoPaginado() {
        var v = ProductView.builder().sku("AAA").build();
        var page = new PageImpl<>(List.of(v), PageRequest.of(0, 3), 3);
        Page<ProductBasicDTO> mapped = mapper.toPage(page);

        assertThat(mapped.getTotalElements()).isEqualTo(3);
        assertThat(mapped.getContent()).hasSize(1);
        assertThat(read(mapped.getContent().get(0), "sku")).isEqualTo("AAA");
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
