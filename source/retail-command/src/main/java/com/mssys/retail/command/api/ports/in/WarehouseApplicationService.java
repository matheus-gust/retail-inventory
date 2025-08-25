package com.mssys.retail.command.api.ports.in;

import com.mssys.retail.command.application.command.warehouse.CreateWarehouseCommand;
import com.mssys.retail.command.application.command.warehouse.DeleteWarehouseCommand;
import com.mssys.retail.command.application.command.warehouse.UpdateWarehouseCommand;

import java.util.UUID;

public interface WarehouseApplicationService {
    UUID create(CreateWarehouseCommand command);
    void update(UUID id, UpdateWarehouseCommand command);
    void delete(DeleteWarehouseCommand command);
}
