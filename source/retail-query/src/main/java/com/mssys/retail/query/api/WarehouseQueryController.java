package com.mssys.retail.query.api;

import com.mssys.retail.query.application.ports.in.warehouse.GetWarehouseUseCase;
import com.mssys.retail.query.application.ports.in.warehouse.ListWarehousesUseCase;
import com.mssys.retail.query.domain.dto.WarehouseBasicDTO;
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
@RequestMapping("/api/query/warehouses")
@RequiredArgsConstructor
public class WarehouseQueryController {
    private final ListWarehousesUseCase listUC;
    private final GetWarehouseUseCase getUC;

    @GetMapping
    @Operation(
            summary = "List warehouses",
            description = "Supports standard Spring Data pagination parameters."
    )
    @Parameters({
            @Parameter(name = "page", description = "Page index (0-based)", example = "0"),
            @Parameter(name = "size", description = "Page size", example = "20"),
            @Parameter(name = "sort", description = "Sorting criteria in the format: property,(asc|desc). " +
                    "Multiple sort params allowed.", example = "asc")
    })
    public Page<WarehouseBasicDTO> list(Pageable pageable){ return listUC.list(pageable); }

    @Operation(summary = "Search warehouse")
    @GetMapping("/{id}")
    public ResponseEntity<WarehouseBasicDTO> byId(@PathVariable UUID id){
        return getUC.byId(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
