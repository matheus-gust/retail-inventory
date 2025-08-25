package com.mssys.retail.command.application.service;

import com.mssys.retail.command.api.ports.in.ProductApplicationService;
import com.mssys.retail.command.application.command.product.CreateProductCommand;
import com.mssys.retail.command.application.command.product.DeleteProductCommand;
import com.mssys.retail.command.application.command.product.UpdateProductCommand;
import com.mssys.retail.command.application.ports.in.product.CreateProductUseCase;
import com.mssys.retail.command.application.ports.in.product.DeleteProductUseCase;
import com.mssys.retail.command.application.ports.in.product.UpdateProductUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductApplicationServiceImpl implements ProductApplicationService {

    private final CreateProductUseCase createProductUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;

    @Override
    public UUID create(CreateProductCommand command) {
        return createProductUseCase.handle(command);
    }

    @Override
    public void update(UUID id, UpdateProductCommand command) {
        updateProductUseCase.handle(id, command);
    }

    @Override
    public void delete(DeleteProductCommand command) {
        deleteProductUseCase.handle(command);
    }
}
