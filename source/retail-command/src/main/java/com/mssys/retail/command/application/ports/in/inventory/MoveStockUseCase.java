package com.mssys.retail.command.application.ports.in.inventory;

import com.mssys.retail.command.application.command.inventory.MoveStockCommand;

import java.util.UUID;

public interface MoveStockUseCase {
    UUID handle(MoveStockCommand cmd);
}
