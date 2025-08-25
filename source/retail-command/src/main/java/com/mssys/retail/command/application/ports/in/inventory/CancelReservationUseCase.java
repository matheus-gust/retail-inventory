package com.mssys.retail.command.application.ports.in.inventory;

import com.mssys.retail.command.application.command.inventory.CancelReservationCommand;

import java.util.UUID;

public interface CancelReservationUseCase {
    UUID handle(CancelReservationCommand cmd);
}
