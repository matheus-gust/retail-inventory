package com.mssys.retail.command.application.ports.in.inventory;

import com.mssys.retail.command.application.command.inventory.ReserveInventoryCommand;

import java.util.UUID;

public interface ReserveInventoryUseCase {
    UUID handle(ReserveInventoryCommand cmd);
}
