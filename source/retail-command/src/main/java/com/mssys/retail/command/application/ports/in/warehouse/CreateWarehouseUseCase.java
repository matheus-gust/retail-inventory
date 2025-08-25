package com.mssys.retail.command.application.ports.in.warehouse;

import com.mssys.retail.command.application.command.warehouse.CreateWarehouseCommand;

import java.util.UUID;

public interface CreateWarehouseUseCase {
    UUID handle(CreateWarehouseCommand cmd);
}
