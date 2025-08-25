package com.mssys.retail.shared.events;

public enum DomainEventType {
    PRODUCT_CREATED("ProductCreated"),
    PRODUCT_UPDATED("ProductUpdated"),
    PRODUCT_REMOVED("ProductRemoved"),

    WAREHOUSE_CREATED("WarehouseCreated"),
    WAREHOUSE_UPDATED("WarehouseUpdated"),
    WAREHOUSE_REMOVED("WarehouseRemoved"),

    INVENTORY_ADJUSTED("InventoryAdjusted"),
    STOCK_RESERVED("StockReserved"),
    STOCK_RELEASED("StockReleased"),
    STOCK_REPLENISHED("StockReplenished"),
    INVENTORY_EXPIRED("InventoryExpired"),

    INVENTORY_SALE_REGISTERED("InventorySaleRegistered"),
    INVENTORY_THRESHOLDS_SET("InventoryThresholdsSet"),
    INVENTORY_MOVED("InventoryMoved");

    private final String value;

    DomainEventType(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static DomainEventType fromValue(String value) {
        for (DomainEventType type : values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown event type: " + value);
    }
}
