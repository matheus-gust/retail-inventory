package com.mssys.retail.command.application.ports.in.warehouse;

import com.mssys.retail.command.application.command.warehouse.DeleteWarehouseCommand;

public interface DeleteWarehouseUseCase {
    void handle(DeleteWarehouseCommand cmd);
}
