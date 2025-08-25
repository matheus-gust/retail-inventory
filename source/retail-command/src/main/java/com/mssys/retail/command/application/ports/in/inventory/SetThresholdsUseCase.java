package com.mssys.retail.command.application.ports.in.inventory;

import com.mssys.retail.command.application.command.inventory.SetThresholdsCommand;

import java.util.UUID;

public interface SetThresholdsUseCase {
    UUID handle(SetThresholdsCommand cmd);
}
