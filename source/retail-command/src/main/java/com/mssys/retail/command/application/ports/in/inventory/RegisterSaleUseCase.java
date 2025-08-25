package com.mssys.retail.command.application.ports.in.inventory;

import com.mssys.retail.command.application.command.inventory.RegisterSaleCommand;

import java.util.UUID;

public interface RegisterSaleUseCase {
    UUID handle(RegisterSaleCommand cmd);
}
