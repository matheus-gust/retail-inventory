package com.mssys.retail.command.api.http;

import com.mssys.retail.command.api.ports.in.WarehouseApplicationService;
import com.mssys.retail.command.application.command.warehouse.CreateWarehouseCommand;
import com.mssys.retail.command.application.command.warehouse.DeleteWarehouseCommand;
import com.mssys.retail.command.application.command.warehouse.UpdateWarehouseCommand;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/commands/warehouses")
@RequiredArgsConstructor
public class WarehouseCommandController {

    private final WarehouseApplicationService service;

    @PostMapping
    public ResponseEntity<UUID> create(@Valid @RequestBody CreateWarehouseCommand command) {
        UUID id = service.create(command);
        return ResponseEntity.ok(id);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable UUID id, @Valid @RequestBody UpdateWarehouseCommand command) {
        service.update(id, command);
        return ResponseEntity.noContent().build();
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(new DeleteWarehouseCommand(id));
        return ResponseEntity.noContent().build();
    }
}
