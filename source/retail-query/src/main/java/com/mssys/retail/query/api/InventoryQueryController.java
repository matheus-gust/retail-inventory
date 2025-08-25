package com.mssys.retail.query.api;

import com.mssys.retail.query.application.ports.in.inventory.GetInventoryBySkuAndWarehouseUseCase;
import com.mssys.retail.query.application.ports.in.inventory.ListInventoriesUseCase;
import com.mssys.retail.query.domain.dto.InventoryBasicDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/query/inventories")
@RequiredArgsConstructor
public class InventoryQueryController {
    private final ListInventoriesUseCase listUC;
    private final GetInventoryBySkuAndWarehouseUseCase getUC;

    @GetMapping
    @Operation(
            summary = "List inventories",
            description = "Supports standard Spring Data pagination parameters."
    )
    @Parameters({
            @Parameter(name = "page", description = "Page index (0-based)", example = "0"),
            @Parameter(name = "size", description = "Page size", example = "20"),
            @Parameter(name = "sort", description = "Sorting criteria in the format: property,(asc|desc). " +
                    "Multiple sort params allowed.", example = "asc")
    })
    public Page<InventoryBasicDTO> list(@RequestParam(required = false) String sku,
                                        @RequestParam(required = false) UUID warehouseId,
                                        Pageable pageable){
        return listUC.list(sku, warehouseId, pageable);
    }

    @GetMapping("/availability")
    public ResponseEntity<InventoryBasicDTO> bySkuAndWarehouse(@RequestParam String sku,
                                                               @RequestParam UUID warehouseId){
        return getUC.bySkuAndWarehouse(sku, warehouseId)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
