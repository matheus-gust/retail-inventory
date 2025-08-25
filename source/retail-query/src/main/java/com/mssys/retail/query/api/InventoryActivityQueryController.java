package com.mssys.retail.query.api;

import com.mssys.retail.query.application.ports.in.ListInventoryActivityUseCase;
import com.mssys.retail.query.domain.dto.InventoryActivityDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/query/inventories/activity")
@RequiredArgsConstructor
public class InventoryActivityQueryController {

    private final ListInventoryActivityUseCase useCase;

    @GetMapping
    @Operation(
            summary = "List activities",
            description = "Supports standard Spring Data pagination parameters."
    )
    @Parameters({
            @Parameter(name = "page", description = "Page index (0-based)", example = "0"),
            @Parameter(name = "size", description = "Page size", example = "20"),
            @Parameter(name = "sort", description = "Sorting criteria in the format: property,(asc|desc). " +
                    "Multiple sort params allowed.", example = "asc")
    })
    public Page<InventoryActivityDTO> list(
            @RequestParam(required = false) String sku,
            @RequestParam(required = false) UUID warehouseId,
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            Pageable pageable) {

        return useCase.list(sku, warehouseId, eventType, from, to, pageable);
    }
}
