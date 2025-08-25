package com.mssys.retail.command.application.mappings;

import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.vo.Ean;
import com.mssys.retail.command.infra.vo.Price;
import com.mssys.retail.command.infra.vo.Sku;
import com.mssys.retail.shared.events.ProductCreatedEvent;
import com.mssys.retail.shared.events.ProductDeletedEvent;
import com.mssys.retail.shared.events.ProductUpdatedEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductMappingTest {

    private static final Instant FIXED = Instant.parse("2024-01-02T03:04:05Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED, ZoneOffset.UTC);

    private ProductEntity product(UUID id, String sku, String ean, BigDecimal price) {
        ProductEntity p = new ProductEntity();
        p.setId(id);
        if (sku != null) p.setSku(new Sku(sku));
        if (ean != null) p.setEan(new Ean(ean));
        if (price != null) p.setPrice(new Price(price));
        p.setName("Nome");
        p.setCategory("Cat");
        p.setBrand("Brand");
        p.setModel("Model");
        return p;
    }

    @Test
    void toCreatedEvent_withClock_mapsAll_andFixedOccurredAt() {
        UUID id = UUID.randomUUID();

        BigDecimal actual   = new BigDecimal("10.00");
        ProductEntity e = product(id, "SKU-1", "7890000000000", actual);

        ProductCreatedEvent evt = ProductMapping.toCreatedEvent(e, FIXED_CLOCK);

        assertEquals(id, evt.getProductId());
        assertEquals("SKU-1", evt.getSku());
        assertEquals("Nome", evt.getName());
        assertEquals("Cat", evt.getCategory());
        assertEquals(actual, evt.getPrice());
        assertEquals("Brand", evt.getBrand());
        assertEquals("Model", evt.getModel());
        assertEquals("7890000000000", evt.getEan());
        assertEquals(FIXED, evt.getOccurredAt());
    }

    @Test
    void toUpdatedEvent_withNullables_mapsNulls_andFixedOccurredAt() {
        UUID id = UUID.randomUUID();
        ProductEntity e = product(id, null, null, null);

        ProductUpdatedEvent evt = ProductMapping.toUpdatedEvent(e, FIXED_CLOCK);

        assertEquals(id, evt.getProductId());
        assertNull(evt.getSku());
        assertNull(evt.getEan());
        assertNull(evt.getPrice());
        assertEquals(FIXED, evt.getOccurredAt());
    }

    @Test
    void toDeletedEvent_setsOnlyId() {
        UUID id = UUID.randomUUID();
        ProductDeletedEvent evt = ProductMapping.toDeletedEvent(product(id, null, null, null), FIXED_CLOCK);
        assertEquals(id, evt.getProductId());
        // (evento de delete não possui occurredAt no código fornecido)
    }

    @Test
    void nullEntity_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ProductMapping.toCreatedEvent(null, FIXED_CLOCK));
        assertThrows(NullPointerException.class, () -> ProductMapping.toUpdatedEvent(null, FIXED_CLOCK));
        assertThrows(NullPointerException.class, () -> ProductMapping.toDeletedEvent(null, FIXED_CLOCK));
    }
}
