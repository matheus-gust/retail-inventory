package com.mssys.retail.command.application.service;

import com.mssys.retail.command.application.command.product.CreateProductCommand;
import com.mssys.retail.command.application.command.product.DeleteProductCommand;
import com.mssys.retail.command.application.command.product.UpdateProductCommand;
import com.mssys.retail.command.application.ports.in.product.CreateProductUseCase;
import com.mssys.retail.command.application.ports.in.product.DeleteProductUseCase;
import com.mssys.retail.command.application.ports.in.product.UpdateProductUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductApplicationServiceImplTest {

    @Mock private CreateProductUseCase createProductUseCase;
    @Mock private UpdateProductUseCase updateProductUseCase;
    @Mock private DeleteProductUseCase deleteProductUseCase;

    @InjectMocks
    private ProductApplicationServiceImpl service;

    @Test
    void create_returnsIdFromUseCase() {
        CreateProductCommand cmd = mock(CreateProductCommand.class);
        UUID expected = UUID.randomUUID();
        when(createProductUseCase.handle(cmd)).thenReturn(expected);

        UUID result = service.create(cmd);

        assertEquals(expected, result);
        verify(createProductUseCase).handle(cmd);
        verifyNoMoreInteractions(createProductUseCase, updateProductUseCase, deleteProductUseCase);
    }

    @Test
    void update_delegatesWithIdAndCommand() {
        UUID id = UUID.randomUUID();
        UpdateProductCommand cmd = mock(UpdateProductCommand.class);

        service.update(id, cmd);

        verify(updateProductUseCase).handle(id, cmd);
        verifyNoMoreInteractions(createProductUseCase, updateProductUseCase, deleteProductUseCase);
    }

    @Test
    void delete_delegatesToUseCase() {
        DeleteProductCommand cmd = mock(DeleteProductCommand.class);

        service.delete(cmd);

        verify(deleteProductUseCase).handle(cmd);
        verifyNoMoreInteractions(createProductUseCase, updateProductUseCase, deleteProductUseCase);
    }

    @Test
    void exceptionFromUseCase_isPropagated() {
        CreateProductCommand cmd = mock(CreateProductCommand.class);
        when(createProductUseCase.handle(cmd)).thenThrow(new RuntimeException("x"));

        org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> service.create(cmd));
    }
}
