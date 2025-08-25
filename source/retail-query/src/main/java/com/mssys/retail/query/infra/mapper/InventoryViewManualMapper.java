package com.mssys.retail.query.infra.mapper;

import com.mssys.retail.query.domain.dto.InventoryBasicDTO;
import com.mssys.retail.query.domain.model.InventoryView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class InventoryViewManualMapper {

    public InventoryBasicDTO toDto(InventoryView v) {
        if (v == null) return null;
        return new InventoryBasicDTO(
                v.getId(),
                v.getProductId(),
                v.getProductSku(),
                v.getWarehouseId(),
                safe(v.getQuantityAvailable()),
                safe(v.getQuantityReserved()),
                availableForSale(v.getQuantityAvailable(), v.getQuantityReserved()),
                safe(v.getQuantityDamaged())
        );
    }

    public Optional<InventoryBasicDTO> toDto(Optional<InventoryView> opt) {
        return opt == null ? Optional.empty() : opt.map(this::toDto);
    }

    public List<InventoryBasicDTO> toDtos(List<InventoryView> list) {
        return list == null ? List.of() : list.stream().map(this::toDto).toList();
    }

    public Page<InventoryBasicDTO> toPage(Page<InventoryView> page) {
        return page == null
                ? Page.empty()
                : new PageImpl<>(toDtos(page.getContent()), page.getPageable(), page.getTotalElements());
    }

    private Integer safe(Integer n) {
        return n == null ? Integer.valueOf(0) : n;
    }

    private Integer availableForSale(Integer available, Integer reserved) {
        Integer a = safe(available);
        Integer r = safe(reserved);
        int diff = a.intValue() - r.intValue();
        return Integer.valueOf(Math.max(0, diff));
    }
}
