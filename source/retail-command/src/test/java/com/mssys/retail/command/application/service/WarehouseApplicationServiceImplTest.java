package com.mssys.retail.command.application.service;

import com.mssys.retail.command.application.command.warehouse.CreateWarehouseCommand;
import com.mssys.retail.command.application.command.warehouse.DeleteWarehouseCommand;
import com.mssys.retail.command.application.command.warehouse.UpdateWarehouseCommand;
import com.mssys.retail.command.application.ports.in.warehouse.CreateWarehouseUseCase;
import com.mssys.retail.command.application.ports.in.warehouse.DeleteWarehouseUseCase;
import com.mssys.retail.command.application.ports.in.warehouse.UpdateWarehouseUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WarehouseApplicationServiceImplTest {

    @Mock private CreateWarehouseUseCase createWarehouseUseCase;
    @Mock private UpdateWarehouseUseCase updateWarehouseUseCase;
    @Mock private DeleteWarehouseUseCase deleteWarehouseUseCase;

    @InjectMocks
    private WarehouseApplicationServiceImpl service;

    @Test
    void create_returnsIdFromUseCase() {
        CreateWarehouseCommand cmd = mock(CreateWarehouseCommand.class);
        UUID expected = UUID.randomUUID();
        when(createWarehouseUseCase.handle(cmd)).thenReturn(expected);

        UUID result = service.create(cmd);

        assertEquals(expected, result);
        verify(createWarehouseUseCase).handle(cmd);
        verifyNoMoreInteractions(createWarehouseUseCase, updateWarehouseUseCase, deleteWarehouseUseCase);
    }

    @Test
    void update_delegatesWithIdAndCommand() {
        UUID id = UUID.randomUUID();
        UpdateWarehouseCommand cmd = mock(UpdateWarehouseCommand.class);

        service.update(id, cmd);

        verify(updateWarehouseUseCase).handle(id, cmd);
        verifyNoMoreInteractions(createWarehouseUseCase, updateWarehouseUseCase, deleteWarehouseUseCase);
    }

    @Test
    void delete_delegatesToUseCase() {
        DeleteWarehouseCommand cmd = mock(DeleteWarehouseCommand.class);

        service.delete(cmd);

        verify(deleteWarehouseUseCase).handle(cmd);
        verifyNoMoreInteractions(createWarehouseUseCase, updateWarehouseUseCase, deleteWarehouseUseCase);
    }

    @Test
    void exceptionFromUseCase_isPropagated() {
        CreateWarehouseCommand cmd = mock(CreateWarehouseCommand.class);
        when(createWarehouseUseCase.handle(cmd)).thenThrow(new IllegalArgumentException("invalid"));

        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> service.create(cmd));
    }
}
