package com.mssys.retail.command.application.command.warehouse;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DeleteWarehouseCommand(
        @NotNull(message = "{validation.id.notnull}") UUID id
) {}