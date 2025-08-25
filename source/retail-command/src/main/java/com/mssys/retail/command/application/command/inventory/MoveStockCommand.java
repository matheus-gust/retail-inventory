package com.mssys.retail.command.application.command.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record MoveStockCommand(
        @NotNull(message = "{validation.productId.notnull}") UUID productId,
        @NotNull(message = "{validation.fromWarehouseId.notnull}") UUID fromWarehouseId,
        @NotNull(message = "{validation.toWarehouseId.notnull}") UUID toWarehouseId,
        @NotNull(message = "{validation.quantity.notnull}")
        @Min(value = 1, message = "{validation.quantity.min}") Integer quantity,
        String location,
        String batchNumber,
        LocalDateTime expirationDate
) {}
