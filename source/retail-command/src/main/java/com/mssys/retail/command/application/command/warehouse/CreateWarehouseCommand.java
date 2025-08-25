package com.mssys.retail.command.application.command.warehouse;

import jakarta.validation.constraints.NotBlank;

public record CreateWarehouseCommand(
        @NotBlank(message = "{validation.name.notblank}") String name,
        @NotBlank(message = "{validation.address.notblank}") String address,
        @NotBlank(message = "{validation.city.notblank}") String city,
        @NotBlank(message = "{validation.state.notblank}") String state,
        @NotBlank(message = "{validation.country.notblank}") String country,
        @NotBlank(message = "{validation.postalCode.notblank}") String postalCode,
        @NotBlank(message = "{validation.phone.notblank}") String phone
) {}
