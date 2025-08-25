package com.mssys.retail.query.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(
        name = "InventoryActivity",
        description = "Timeline entry for inventory events (reservations, replenishments, adjustments, etc.).",
        example = """
    {
      "id": "84fb39ac-2cbf-41f4-8e5a-3dd201d9df0e",
      "eventType": "STOCK_REPLENISHED",
      "productId": "47c70f29-228e-4c59-83ab-ff4c5a4c2e91",
      "productSku": "SKU-ABC-123",
      "warehouseId": "e2f1a226-4f04-4a60-9d9d-77a2e0a0c4a7",
      "deltaAvailable": 100,
      "deltaReserved": 0,
      "occurredAt": "2025-08-20T14:35:00"
    }
    """
)
public record InventoryActivityDTO(
        @Schema(description = "Activity unique identifier", example = "84fb39ac-2cbf-41f4-8e5a-3dd201d9df0e")
        UUID id,
        @Schema(description = "Event type (e.g. STOCK_RESERVED, STOCK_REPLENISHED, INVENTORY_ADJUSTED)", example = "STOCK_REPLENISHED")
        String eventType,
        @Schema(description = "Product ID", example = "47c70f29-228e-4c59-83ab-ff4c5a4c2e91")
        UUID productId,
        @Schema(description = "Product SKU", example = "SKU-ABC-123")
        String productSku,
        @Schema(description = "Warehouse ID", example = "e2f1a226-4f04-4a60-9d9d-77a2e0a0c4a7")
        UUID warehouseId,
        @Schema(description = "Delta applied to available quantity (can be positive/negative)", example = "100")
        Integer deltaAvailable,
        @Schema(description = "Delta applied to reserved quantity (can be positive/negative)", example = "0")
        Integer deltaReserved,
        @Schema(description = "Event timestamp in ISO-8601 format", example = "2025-08-20T14:35:00")
        LocalDateTime occurredAt
) {}
