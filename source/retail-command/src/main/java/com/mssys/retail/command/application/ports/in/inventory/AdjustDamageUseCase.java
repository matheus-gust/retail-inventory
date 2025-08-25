package com.mssys.retail.command.application.ports.in.inventory;

import com.mssys.retail.command.application.command.inventory.AdjustDamageCommand;

import java.util.UUID;

public interface AdjustDamageUseCase {
    UUID handle(AdjustDamageCommand cmd);
}
