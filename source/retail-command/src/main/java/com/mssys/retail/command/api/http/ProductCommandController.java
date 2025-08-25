package com.mssys.retail.command.api.http;

import com.mssys.retail.command.api.ports.in.ProductApplicationService;
import com.mssys.retail.command.application.command.product.CreateProductCommand;
import com.mssys.retail.command.application.command.product.DeleteProductCommand;
import com.mssys.retail.command.application.command.product.UpdateProductCommand;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.UUID;


@RestController
@RequestMapping("/api/commands/products")
@RequiredArgsConstructor
public class ProductCommandController {

    private final ProductApplicationService service;

    @PostMapping
    public ResponseEntity<UUID> create(@Valid @RequestBody CreateProductCommand command) {
        UUID id = service.create(command);
        return ResponseEntity.ok(id);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable UUID id, @Valid @RequestBody UpdateProductCommand command) {
        service.update(id, command);
        return ResponseEntity.noContent().build();
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(new DeleteProductCommand(id));
        return ResponseEntity.noContent().build();
    }
}
