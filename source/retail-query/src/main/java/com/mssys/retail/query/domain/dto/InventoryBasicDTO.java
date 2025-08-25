package com.mssys.retail.query.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(
        name = "InventoryBasic",
        description = "Basic inventory view for a product at a specific warehouse.",
        example = """
    {
      "id": "9d25e9fa-36d4-493e-b4e0-18338c1f632c",
      "productId": "47c70f29-228e-4c59-83ab-ff4c5a4c2e91",
      "productSku": "SKU-ABC-123",
      "warehouseId": "e2f1a226-4f04-4a60-9d9d-77a2e0a0c4a7",
      "quantityAvailable": 120,
      "quantityReserved": 10,
      "availableForSale": 110,
      "quantityDameged": 0
    }
    """
)
public record InventoryBasicDTO(
        @Schema(description = "Inventory unique identifier", example = "9d25e9fa-36d4-493e-b4e0-18338c1f632c")
        UUID id,
        @Schema(description = "Associated product ID", example = "47c70f29-228e-4c59-83ab-ff4c5a4c2e91")
        UUID productId,
        @Schema(description = "Associated product SKU", example = "SKU-ABC-123")
        String productSku,
        @Schema(description = "Warehouse ID", example = "e2f1a226-4f04-4a60-9d9d-77a2e0a0c4a7")
        UUID warehouseId,
        @Schema(description = "Available quantity", example = "120")
        Integer quantityAvailable,
        @Schema(description = "Reserved quantity", example = "10")
        Integer quantityReserved,
        @Schema(description = "Available for sale (derived)", example = "110")
        Integer availableForSale,
        @Schema(description = "Damaged/unusable quantity", example = "0")
        Integer quantityDameged
) {}
