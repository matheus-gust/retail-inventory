package com.mssys.retail.command.application.command.inventory;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SetThresholdsCommand(
        @NotNull(message = "{validation.productId.notnull}") UUID productId,
        @NotNull(message = "{validation.warehouseId.notnull}") UUID warehouseId,
        @NotNull(message = "{validation.minStock.notnull}") Integer minimumStockLevel,
        @NotNull(message = "{validation.maxStock.notnull}") Integer maximumStockLevel
) {}