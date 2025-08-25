package com.mssys.retail.query.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(
        name = "ProductBasic",
        description = "Basic product view.",
        example = """
    {
      "id": "47c70f29-228e-4c59-83ab-ff4c5a4c2e91",
      "sku": "SKU-ABC-123",
      "name": "Example Product",
      "category": "Category A",
      "brand": "Brand X",
      "priceAmount": 199.90,
      "priceCurrency": "BRL"
    }
    """
)
public record ProductBasicDTO(
        @Schema(description = "Product unique identifier", example = "47c70f29-228e-4c59-83ab-ff4c5a4c2e91")
        UUID id,
        @Schema(description = "Product SKU", example = "SKU-ABC-123")
        String sku,
        @Schema(description = "Product name", example = "Example Product")
        String name,
        @Schema(description = "Product category", example = "Category A")
        String category,
        @Schema(description = "Brand/manufacturer name", example = "Brand X")
        String brand,
        @Schema(description = "Unit price", example = "199.90")
        BigDecimal priceAmount,
        @Schema(description = "Currency ISO-4217 code", example = "BRL")
        String priceCurrency
) {}
