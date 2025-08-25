package com.mssys.retail.command.application.command.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateProductCommand(
        @NotBlank(message = "{validation.sku.notblank}") String sku,
        @NotBlank(message = "{validation.name.notblank}") String name,
        String description,
        @NotBlank(message = "{validation.category.notblank}") String category,
        @NotNull(message = "{validation.price.notnull}")
        @DecimalMin(value = "0.01", message = "{validation.price.min}") BigDecimal price,
        @NotBlank(message = "{validation.brand.notblank}") String brand,
        String model,
        String ean
) {}
