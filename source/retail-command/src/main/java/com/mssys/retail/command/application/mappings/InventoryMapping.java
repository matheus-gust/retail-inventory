package com.mssys.retail.command.application.mappings;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

import com.mssys.retail.command.infra.persistence.entity.InventoryEntity;
import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import com.mssys.retail.command.infra.vo.Sku;

import com.mssys.retail.shared.events.InventoryAdjustedEvent;
import com.mssys.retail.shared.events.InventoryMovedEvent;
import com.mssys.retail.shared.events.InventoryReservationCanceledEvent;
import com.mssys.retail.shared.events.InventoryReservedEvent;
import com.mssys.retail.shared.events.InventoryRestockedEvent;
import com.mssys.retail.shared.events.InventorySaleRegisteredEvent;
import com.mssys.retail.shared.events.InventoryThresholdsSetEvent;

public final class InventoryMapping {

    private InventoryMapping() {}

    public static InventoryAdjustedEvent toAdjustedEvent(
            InventoryEntity inv, ProductEntity product, WarehouseEntity warehouse,
            int quantityDamaged, String reason) {
        return toAdjustedEvent(inv, product, warehouse, quantityDamaged, reason, Clock.systemUTC());
    }

    private static InventoryAdjustedEvent toAdjustedEvent(
            InventoryEntity inv, ProductEntity product, WarehouseEntity warehouse,
            int quantityDamaged, String reason, Clock clock) {

        Objects.requireNonNull(inv, "inventory must not be null");
        Objects.requireNonNull(warehouse, "warehouse must not be null");
        Objects.requireNonNull(product, "product must not be null");

        Sku sku = product.getSku();

        return InventoryAdjustedEvent.builder()
                .inventoryId(inv.getId())
                .warehouseId(warehouse.getId())
                .sku(sku != null ? sku.getValue() : null)
                .quantityDamaged(quantityDamaged)
                .reason(reason)
                .occurredAt(Instant.now(clock))
                .build();
    }

    public static InventoryReservationCanceledEvent toReservationCanceledEvent(
            InventoryEntity inv, ProductEntity product, WarehouseEntity warehouse, int quantity) {
        return toReservationCanceledEvent(inv, product, warehouse, quantity, Clock.systemUTC());
    }

    private static InventoryReservationCanceledEvent toReservationCanceledEvent(
            InventoryEntity inv, ProductEntity product, WarehouseEntity warehouse, int quantity, Clock clock) {

        Objects.requireNonNull(inv, "inventory must not be null");
        Objects.requireNonNull(warehouse, "warehouse must not be null");
        Objects.requireNonNull(product, "product must not be null");

        Sku sku = product.getSku();

        return InventoryReservationCanceledEvent.builder()
                .inventoryId(inv.getId())
                .warehouseId(warehouse.getId())
                .sku(sku != null ? sku.getValue() : null)
                .quantity(quantity)
                .occurredAt(Instant.now(clock))
                .build();
    }

    public static InventoryMovedEvent toMovedEvent(
            ProductEntity product, WarehouseEntity from, WarehouseEntity to, int quantityMoved) {
        return toMovedEvent(product, from, to, quantityMoved, Clock.systemUTC());
    }

    private static InventoryMovedEvent toMovedEvent(
            ProductEntity product, WarehouseEntity from, WarehouseEntity to, int quantityMoved, Clock clock) {

        Objects.requireNonNull(product, "product must not be null");
        Objects.requireNonNull(from, "from warehouse must not be null");
        Objects.requireNonNull(to, "to warehouse must not be null");

        Sku sku = product.getSku();

        return InventoryMovedEvent.builder()
                .fromWarehouseId(from.getId())
                .toWarehouseId(to.getId())
                .sku(sku != null ? sku.getValue() : null)
                .quantityMoved(quantityMoved)
                .occurredAt(Instant.now(clock))
                .build();
    }

    public static InventorySaleRegisteredEvent toSaleRegisteredEvent(
            InventoryEntity inv, ProductEntity product, WarehouseEntity warehouse, int quantity) {
        return toSaleRegisteredEvent(inv, product, warehouse, quantity, Clock.systemUTC());
    }

    private static InventorySaleRegisteredEvent toSaleRegisteredEvent(
            InventoryEntity inv, ProductEntity product, WarehouseEntity warehouse, int quantity, Clock clock) {

        Objects.requireNonNull(inv, "inventory must not be null");
        Objects.requireNonNull(warehouse, "warehouse must not be null");
        Objects.requireNonNull(product, "product must not be null");

        Sku sku = product.getSku();

        return InventorySaleRegisteredEvent.builder()
                .inventoryId(inv.getId())
                .warehouseId(warehouse.getId())
                .sku(sku != null ? sku.getValue() : null)
                .quantity(quantity)
                .occurredAt(Instant.now(clock))
                .build();
    }

    public static InventoryReservedEvent toReservedEvent(
            InventoryEntity inv, ProductEntity product, WarehouseEntity warehouse, int quantity) {
        return toReservedEvent(inv, product, warehouse, quantity, Clock.systemUTC());
    }

    private static InventoryReservedEvent toReservedEvent(
            InventoryEntity inv, ProductEntity product, WarehouseEntity warehouse, int quantity, Clock clock) {

        Objects.requireNonNull(inv, "inventory must not be null");
        Objects.requireNonNull(warehouse, "warehouse must not be null");
        Objects.requireNonNull(product, "product must not be null");

        Sku sku = product.getSku();

        return InventoryReservedEvent.builder()
                .inventoryId(inv.getId())
                .warehouseId(warehouse.getId())
                .sku(sku != null ? sku.getValue() : null)
                .quantity(quantity)
                .occurredAt(Instant.now(clock))
                .build();
    }

    public static InventoryRestockedEvent toRestockedEvent(
            InventoryEntity inv, ProductEntity product, WarehouseEntity warehouse, int quantity) {
        return toRestockedEvent(inv, product, warehouse, quantity, Clock.systemUTC());
    }

    private static InventoryRestockedEvent toRestockedEvent(
            InventoryEntity inv, ProductEntity product, WarehouseEntity warehouse, int quantity, Clock clock) {

        Objects.requireNonNull(inv, "inventory must not be null");
        Objects.requireNonNull(warehouse, "warehouse must not be null");
        Objects.requireNonNull(product, "product must not be null");

        Sku sku = product.getSku();

        return InventoryRestockedEvent.builder()
                .inventoryId(inv.getId())
                .productId(product.getId())
                .warehouseId(warehouse.getId())
                .sku(sku != null ? sku.getValue() : null)
                .quantity(quantity)
                .occurredAt(Instant.now(clock))
                .build();
    }

    public static InventoryThresholdsSetEvent toThresholdsSetEvent(
            InventoryEntity inv, ProductEntity productEntity, WarehouseEntity warehouse, int minimumStockLevel, int maximumStockLevel) {
        return toThresholdsSetEvent(inv, productEntity, warehouse, minimumStockLevel, maximumStockLevel, Clock.systemUTC());
    }

    private static InventoryThresholdsSetEvent toThresholdsSetEvent(
            InventoryEntity inv, ProductEntity productEntity, WarehouseEntity warehouse, int minimumStockLevel, int maximumStockLevel, Clock clock) {

        Objects.requireNonNull(inv, "inventory must not be null");

        return InventoryThresholdsSetEvent.builder()
                .inventoryId(inv.getId())
                .productSku(productEntity.getSku().getValue())
                .warehouseId(warehouse.getId())
                .minimumStockLevel(minimumStockLevel)
                .maximumStockLevel(maximumStockLevel)
                .occurredAt(Instant.now(clock))
                .build();
    }
}
