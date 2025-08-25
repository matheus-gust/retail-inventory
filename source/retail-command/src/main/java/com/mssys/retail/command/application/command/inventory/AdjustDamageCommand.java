package com.mssys.retail.command.application.command.inventory;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AdjustDamageCommand(
        @NotNull(message = "{validation.productId.notnull}") UUID productId,
        @NotNull(message = "{validation.warehouseId.notnull}") UUID warehouseId,
        @NotNull(message = "{validation.quantity.notnull}")
        @Min(value = 1, message = "{validation.quantity.min}") Integer quantity,
        @NotBlank(message = "{validation.reason.notblank}") String reason
) {}