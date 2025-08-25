package com.mssys.retail.command.application.ports.in.product;

import com.mssys.retail.command.application.command.product.UpdateProductCommand;

import java.util.UUID;

public interface UpdateProductUseCase {
    void handle(UUID id, UpdateProductCommand cmd);
}
