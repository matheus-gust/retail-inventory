package com.mssys.retail.command.application.service;

import com.mssys.retail.command.api.ports.in.InventoryApplicationService;
import com.mssys.retail.command.api.ports.in.WarehouseApplicationService;
import com.mssys.retail.command.application.command.inventory.*;
import com.mssys.retail.command.application.command.warehouse.CreateWarehouseCommand;
import com.mssys.retail.command.application.command.warehouse.DeleteWarehouseCommand;
import com.mssys.retail.command.application.command.warehouse.UpdateWarehouseCommand;
import com.mssys.retail.command.application.ports.in.inventory.*;
import com.mssys.retail.command.application.ports.in.warehouse.CreateWarehouseUseCase;
import com.mssys.retail.command.application.ports.in.warehouse.DeleteWarehouseUseCase;
import com.mssys.retail.command.application.ports.in.warehouse.UpdateWarehouseUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryApplicationServiceImpl implements InventoryApplicationService {

    private final RestockInventoryUseCase restockUseCase;
    private final ReserveInventoryUseCase reserveUseCase;
    private final CancelReservationUseCase cancelReservationUseCase;
    private final RegisterSaleUseCase registerSaleUseCase;
    private final AdjustDamageUseCase adjustDamageUseCase;
    private final SetThresholdsUseCase setThresholdsUseCase;
    private final MoveStockUseCase moveStockUseCase;

    @Override
    public void restock(RestockInventoryCommand command) {
        restockUseCase.handle(command);
    }

    @Override
    public void reserve(ReserveInventoryCommand command) {
        reserveUseCase.handle(command);
    }

    @Override
    public void cancelReservation(CancelReservationCommand command) {
        cancelReservationUseCase.handle(command);
    }

    @Override
    public void registerSale(RegisterSaleCommand command) {
        registerSaleUseCase.handle(command);
    }

    @Override
    public void adjustDamage(AdjustDamageCommand command) {
        adjustDamageUseCase.handle(command);
    }

    @Override
    public void setThresholds(SetThresholdsCommand command) {
        setThresholdsUseCase.handle(command);
    }

    @Override
    public void moveStock(MoveStockCommand command) {
        moveStockUseCase.handle(command);
    }
}
