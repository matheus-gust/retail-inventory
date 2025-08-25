package com.mssys.retail.command.api.http;

import com.mssys.retail.command.api.ports.in.InventoryApplicationService;
import com.mssys.retail.command.application.command.inventory.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/commands/inventories")
@RequiredArgsConstructor
public class InventoryCommandController {

    private final InventoryApplicationService service;

    @PostMapping("/restock")
    public ResponseEntity<Void> restock(@Valid @RequestBody RestockInventoryCommand command) {
        service.restock(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reserve")
    public ResponseEntity<Void> reserve(@Valid @RequestBody ReserveInventoryCommand command) {
        service.reserve(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/cancel-reservation")
    public ResponseEntity<Void> cancelReservation(@Valid @RequestBody CancelReservationCommand command) {
        service.cancelReservation(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/sale")
    public ResponseEntity<Void> registerSale(@Valid @RequestBody RegisterSaleCommand command) {
        service.registerSale(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/damage")
    public ResponseEntity<Void> adjustDamage(@Valid @RequestBody AdjustDamageCommand command) {
        service.adjustDamage(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/thresholds")
    public ResponseEntity<Void> setThresholds(@Valid @RequestBody SetThresholdsCommand command) {
        service.setThresholds(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/move")
    public ResponseEntity<Void> moveStock(@Valid @RequestBody MoveStockCommand command) {
        service.moveStock(command);
        return ResponseEntity.ok().build();
    }
}
