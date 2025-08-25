package com.mssys.retail.query.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(
        name = "WarehouseBasic",
        description = "Basic warehouse view.",
        example = """
    {
      "id": "e2f1a226-4f04-4a60-9d9d-77a2e0a0c4a7",
      "name": "Central Warehouse - SP",
      "address": "Rua A, 123",
      "city": "São Paulo",
      "state": "SP",
      "country": "BR",
      "postalCode": "01000-000",
      "phone": "+55 11 99999-0000"
    }
    """
)
public record WarehouseBasicDTO(
        @Schema(description = "Warehouse unique identifier", example = "e2f1a226-4f04-4a60-9d9d-77a2e0a0c4a7")
        UUID id,
        @Schema(description = "Warehouse name", example = "Central Warehouse - SP")
        String name,
        @Schema(description = "Street address", example = "Rua A, 123")
        String address,
        @Schema(description = "City name", example = "São Paulo")
        String city,
        @Schema(description = "State/region code", example = "SP")
        String state,
        @Schema(description = "Country code (ISO-2)", example = "BR")
        String country,
        @Schema(description = "Postal code", example = "01000-000")
        String postalCode,
        @Schema(description = "Contact phone number", example = "+55 11 99999-0000")
        String phone
) {}
