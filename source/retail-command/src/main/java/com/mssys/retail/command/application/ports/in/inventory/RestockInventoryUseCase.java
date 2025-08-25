package com.mssys.retail.command.application.ports.in.inventory;

import com.mssys.retail.command.application.command.inventory.RestockInventoryCommand;

import java.util.UUID;

public interface RestockInventoryUseCase {
    UUID handle(RestockInventoryCommand cmd);
}