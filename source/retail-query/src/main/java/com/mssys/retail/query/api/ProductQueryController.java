package com.mssys.retail.query.api;

import com.mssys.retail.query.application.ports.in.product.GetProductBySkuUseCase;
import com.mssys.retail.query.application.ports.in.product.ListProductsUseCase;
import com.mssys.retail.query.domain.dto.ProductBasicDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/query/products")
@RequiredArgsConstructor
public class ProductQueryController {
    private final ListProductsUseCase listUC;
    private final GetProductBySkuUseCase getUC;

    @GetMapping
    @Operation(
            summary = "List products",
            description = "Supports standard Spring Data pagination parameters."
    )
    @Parameters({
            @Parameter(name = "page", description = "Page index (0-based)", example = "0"),
            @Parameter(name = "size", description = "Page size", example = "20"),
            @Parameter(name = "sort", description = "Sorting criteria in the format: property,(asc|desc). " +
                    "Multiple sort params allowed.", example = "asc")
    })
    public Page<ProductBasicDTO> list(Pageable pageable){ return listUC.list(pageable); }

    @GetMapping("/{sku}")
    public ResponseEntity<ProductBasicDTO> bySku(@PathVariable String sku){
        return getUC.bySku(sku).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
