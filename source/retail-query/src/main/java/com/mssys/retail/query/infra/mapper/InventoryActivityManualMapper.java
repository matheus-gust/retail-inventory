package com.mssys.retail.query.infra.mapper;

import com.mssys.retail.query.domain.dto.InventoryActivityDTO;
import com.mssys.retail.query.domain.model.InventoryActivityView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InventoryActivityManualMapper {

    public InventoryActivityDTO toDto(InventoryActivityView v) {
        if (v == null) return null;
        return new InventoryActivityDTO(
                v.getId(),
                v.getEventType(),
                v.getProductId(),
                v.getProductSku(),
                v.getWarehouseId(),
                v.getDeltaAvailable(),
                v.getDeltaReserved(),
                v.getOccurredAt()
        );
    }

    public List<InventoryActivityDTO> toDtos(List<InventoryActivityView> list) {
        return list == null ? List.of() : list.stream().map(this::toDto).toList();
    }

    public Page<InventoryActivityDTO> toPage(Page<InventoryActivityView> page) {
        return page == null
                ? Page.empty()
                : new PageImpl<>(toDtos(page.getContent()), page.getPageable(), page.getTotalElements());
    }
}
