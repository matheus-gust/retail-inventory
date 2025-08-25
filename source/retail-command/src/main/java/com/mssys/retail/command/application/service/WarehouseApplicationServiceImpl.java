package com.mssys.retail.command.application.service;

import com.mssys.retail.command.api.ports.in.WarehouseApplicationService;
import com.mssys.retail.command.application.command.warehouse.CreateWarehouseCommand;
import com.mssys.retail.command.application.command.warehouse.DeleteWarehouseCommand;
import com.mssys.retail.command.application.command.warehouse.UpdateWarehouseCommand;
import com.mssys.retail.command.application.ports.in.warehouse.CreateWarehouseUseCase;
import com.mssys.retail.command.application.ports.in.warehouse.DeleteWarehouseUseCase;
import com.mssys.retail.command.application.ports.in.warehouse.UpdateWarehouseUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WarehouseApplicationServiceImpl implements WarehouseApplicationService {

    private final CreateWarehouseUseCase createWarehouseUseCase;
    private final UpdateWarehouseUseCase updateWarehouseUseCase;
    private final DeleteWarehouseUseCase deleteWarehouseUseCase;

    @Override
    public UUID create(CreateWarehouseCommand command) {
        return createWarehouseUseCase.handle(command);
    }

    @Override
    public void update(UUID id, UpdateWarehouseCommand command) {
        updateWarehouseUseCase.handle(id, command);

    }

    @Override
    public void delete(DeleteWarehouseCommand command) {
        deleteWarehouseUseCase.handle(command);
    }
}
