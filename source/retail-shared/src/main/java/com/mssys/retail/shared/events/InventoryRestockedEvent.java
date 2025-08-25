package com.mssys.retail.shared.events;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.time.Instant;
import java.util.UUID;

@Value @Builder @Jacksonized
public class InventoryRestockedEvent {
    UUID inventoryId;
    UUID productId;
    UUID warehouseId;
    String sku;
    int quantity;
    Instant occurredAt;
}
