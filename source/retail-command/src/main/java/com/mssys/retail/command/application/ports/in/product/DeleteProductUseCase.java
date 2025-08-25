package com.mssys.retail.command.application.ports.in.product;

import com.mssys.retail.command.application.command.product.DeleteProductCommand;

public interface DeleteProductUseCase {
    void handle(DeleteProductCommand cmd);
}
