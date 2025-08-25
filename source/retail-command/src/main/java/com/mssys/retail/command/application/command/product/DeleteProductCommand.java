package com.mssys.retail.command.application.command.product;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DeleteProductCommand(
        @NotNull(message = "{validation.id.notnull}") UUID id
) {}