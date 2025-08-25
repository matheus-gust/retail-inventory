package com.mssys.retail.command.api.ports.in;

import com.mssys.retail.command.application.command.product.CreateProductCommand;
import com.mssys.retail.command.application.command.product.DeleteProductCommand;
import com.mssys.retail.command.application.command.product.UpdateProductCommand;

import java.util.UUID;

public interface ProductApplicationService {
    UUID create(CreateProductCommand command);
    void update(UUID id, UpdateProductCommand command);
    void delete(DeleteProductCommand command);
}
