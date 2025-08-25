package com.mssys.retail.command.api.ports.in;

import com.mssys.retail.command.application.command.inventory.*;

public interface InventoryApplicationService {
    void restock(RestockInventoryCommand command);
    void reserve(ReserveInventoryCommand command);
    void cancelReservation(CancelReservationCommand command);
    void registerSale(RegisterSaleCommand command);
    void adjustDamage(AdjustDamageCommand command);
    void setThresholds(SetThresholdsCommand command);
    void moveStock(MoveStockCommand command);
}
