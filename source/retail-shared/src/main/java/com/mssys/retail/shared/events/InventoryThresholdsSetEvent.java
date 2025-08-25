package com.mssys.retail.shared.events;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.time.Instant;
import java.util.UUID;

@Value @Builder @Jacksonized
public class InventoryThresholdsSetEvent {
    UUID inventoryId;
    String productSku;
    UUID warehouseId;
    int minimumStockLevel;
    int maximumStockLevel;
    Instant occurredAt;
}
