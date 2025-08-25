package com.mssys.retail.command.application.ports.in.product;

import com.mssys.retail.command.application.command.product.CreateProductCommand;

import java.util.UUID;

public interface CreateProductUseCase {
    UUID handle(CreateProductCommand cmd);
}
