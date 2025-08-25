package com.mssys.retail.command.application.ports.in.warehouse;

import com.mssys.retail.command.application.command.warehouse.UpdateWarehouseCommand;

import java.util.UUID;

public interface UpdateWarehouseUseCase {
    void handle(UUID id, UpdateWarehouseCommand cmd);
}
