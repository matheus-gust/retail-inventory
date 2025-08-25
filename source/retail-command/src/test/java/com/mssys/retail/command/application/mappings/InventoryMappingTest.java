package com.mssys.retail.command.application.mappings;

import com.mssys.retail.command.infra.persistence.entity.InventoryEntity;
import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import com.mssys.retail.command.infra.vo.Sku;
import com.mssys.retail.shared.events.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InventoryMappingTest {

    private InventoryEntity inv(UUID id) {
        InventoryEntity e = new InventoryEntity();
        e.setId(id);
        return e;
    }
    private ProductEntity product(UUID id, String sku) {
        ProductEntity p = new ProductEntity();
        p.setId(id);
        if (sku != null) p.setSku(new Sku(sku));
        return p;
    }
    private WarehouseEntity wh(UUID id) {
        WarehouseEntity w = new WarehouseEntity();
        w.setId(id);
        return w;
    }

    @Test
    void toAdjustedEvent_mapsAll_andSetsOccurredAt() {
        UUID invId = UUID.randomUUID(), whId = UUID.randomUUID(), prodId = UUID.randomUUID();
        InventoryEntity i = inv(invId);
        ProductEntity p = product(prodId, "SKU-1");
        WarehouseEntity w = wh(whId);

        Instant before = Instant.now();
        InventoryAdjustedEvent evt = InventoryMapping.toAdjustedEvent(i, p, w, 3, "Quebra");
        Instant after = Instant.now();

        assertEquals(invId, evt.getInventoryId());
        assertEquals(whId, evt.getWarehouseId());
        assertEquals("SKU-1", evt.getSku());
        assertEquals(3, evt.getQuantityDamaged());
        assertEquals("Quebra", evt.getReason());
        assertTrue(!evt.getOccurredAt().isBefore(before) && !evt.getOccurredAt().isAfter(after));
    }

    @Test
    void toReservationCanceledEvent_mapsAll_andSetsOccurredAt() {
        UUID invId = UUID.randomUUID(), whId = UUID.randomUUID(), prodId = UUID.randomUUID();
        InventoryReservationCanceledEvent evt = InventoryMapping.toReservationCanceledEvent(
                inv(invId), product(prodId, "ABC"), wh(whId), 5);

        assertEquals(invId, evt.getInventoryId());
        assertEquals(whId, evt.getWarehouseId());
        assertEquals("ABC", evt.getSku());
        assertEquals(5, evt.getQuantity());
        assertNotNull(evt.getOccurredAt());
    }

    @Test
    void toMovedEvent_mapsAll_andSetsOccurredAt() {
        UUID fromId = UUID.randomUUID(), toId = UUID.randomUUID(), prodId = UUID.randomUUID();
        ProductEntity p = product(prodId, "SKU-X");
        WarehouseEntity from = wh(fromId);
        WarehouseEntity to = wh(toId);

        InventoryMovedEvent evt = InventoryMapping.toMovedEvent(p, from, to, 7);

        assertEquals(fromId, evt.getFromWarehouseId());
        assertEquals(toId, evt.getToWarehouseId());
        assertEquals("SKU-X", evt.getSku());
        assertEquals(7, evt.getQuantityMoved());
        assertNotNull(evt.getOccurredAt());
    }

    @Test
    void toSaleRegisteredEvent_mapsAll_andSetsOccurredAt() {
        UUID invId = UUID.randomUUID(), whId = UUID.randomUUID(), prodId = UUID.randomUUID();

        InventorySaleRegisteredEvent evt = InventoryMapping.toSaleRegisteredEvent(
                inv(invId), product(prodId, "SKU-Z"), wh(whId), 9);

        assertEquals(invId, evt.getInventoryId());
        assertEquals(whId, evt.getWarehouseId());
        assertEquals("SKU-Z", evt.getSku());
        assertEquals(9, evt.getQuantity());
        assertNotNull(evt.getOccurredAt());
    }

    @Test
    void toReservedEvent_mapsAll_andSetsOccurredAt() {
        UUID invId = UUID.randomUUID(), whId = UUID.randomUUID(), prodId = UUID.randomUUID();

        InventoryReservedEvent evt = InventoryMapping.toReservedEvent(
                inv(invId), product(prodId, "SKU-Y"), wh(whId), 4);

        assertEquals(invId, evt.getInventoryId());
        assertEquals(whId, evt.getWarehouseId());
        assertEquals("SKU-Y", evt.getSku());
        assertEquals(4, evt.getQuantity());
        assertNotNull(evt.getOccurredAt());
    }

    @Test
    void toRestockedEvent_mapsAll_andSetsOccurredAt() {
        UUID invId = UUID.randomUUID(), whId = UUID.randomUUID(), prodId = UUID.randomUUID();
        ProductEntity p = product(prodId, "S1");

        InventoryRestockedEvent evt = InventoryMapping.toRestockedEvent(inv(invId), p, wh(whId), 11);

        assertEquals(invId, evt.getInventoryId());
        assertEquals(prodId, evt.getProductId());
        assertEquals(whId, evt.getWarehouseId());
        assertEquals("S1", evt.getSku());
        assertEquals(11, evt.getQuantity());
        assertNotNull(evt.getOccurredAt());
    }

    @Test
    void nullGuards_throwNPE() {
        UUID invId = UUID.randomUUID(), whId = UUID.randomUUID(), prodId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () ->
                InventoryMapping.toAdjustedEvent(null, product(prodId, "S"), wh(whId), 1, "r"));
        assertThrows(NullPointerException.class, () ->
                InventoryMapping.toReservedEvent(inv(invId), null, wh(whId), 1));
        assertThrows(IllegalArgumentException.class, () ->
                InventoryMapping.toSaleRegisteredEvent(inv(invId), product(prodId, "S"), null, 1));
    }

    @Test
    void nullSku_isAllowed_setsSkuNull() {
        UUID invId = UUID.randomUUID(), whId = UUID.randomUUID(), prodId = UUID.randomUUID();
        InventoryReservedEvent evt = InventoryMapping.toReservedEvent(
                inv(invId), product(prodId, null), wh(whId), 1);
        assertNull(evt.getSku());
    }
}
