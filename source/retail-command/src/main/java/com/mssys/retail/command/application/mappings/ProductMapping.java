package com.mssys.retail.command.application.mappings;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

import com.mssys.retail.command.infra.persistence.entity.ProductEntity;
import com.mssys.retail.command.infra.vo.Sku;
import com.mssys.retail.command.infra.vo.Ean;
import com.mssys.retail.command.infra.vo.Price;

import com.mssys.retail.shared.events.ProductCreatedEvent;
import com.mssys.retail.shared.events.ProductUpdatedEvent;
import com.mssys.retail.shared.events.ProductDeletedEvent;

public final class ProductMapping {

    public static ProductCreatedEvent toCreatedEvent(ProductEntity entity) {
        return toCreatedEvent(entity, Clock.systemUTC());
    }

    static ProductCreatedEvent toCreatedEvent(ProductEntity entity, Clock clock) {
        Objects.requireNonNull(entity, "entity must not be null");

        Sku sku = entity.getSku();
        Ean ean = entity.getEan();
        Price price = entity.getPrice();

        String skuValue = sku != null ? sku.getValue() : null;
        String eanValue = ean != null ? ean.getValue() : null;
        BigDecimal priceValue = price != null ? price.getAmount() : null;

        return ProductCreatedEvent.builder()
                .productId(entity.getId())
                .sku(skuValue)
                .name(entity.getName())
                .category(entity.getCategory())
                .price(priceValue)
                .brand(entity.getBrand())
                .model(entity.getModel())
                .ean(eanValue)
                .occurredAt(Instant.now(clock))
                .build();
    }

    public static ProductUpdatedEvent toUpdatedEvent(ProductEntity entity) {
        return toUpdatedEvent(entity, Clock.systemUTC());
    }

    static ProductUpdatedEvent toUpdatedEvent(ProductEntity entity, Clock clock) {
        Objects.requireNonNull(entity, "entity must not be null");

        Sku sku = entity.getSku();
        Ean ean = entity.getEan();
        Price price = entity.getPrice();

        String skuValue = sku != null ? sku.getValue() : null;
        String eanValue = ean != null ? ean.getValue() : null;
        BigDecimal priceValue = price != null ? price.getAmount() : null;

        return ProductUpdatedEvent.builder()
                .productId(entity.getId())
                .sku(skuValue)
                .name(entity.getName())
                .category(entity.getCategory())
                .price(priceValue)
                .brand(entity.getBrand())
                .model(entity.getModel())
                .ean(eanValue)
                .occurredAt(Instant.now(clock))
                .build();
    }

    public static ProductDeletedEvent toDeletedEvent(ProductEntity entity) {
        return toDeletedEvent(entity, Clock.systemUTC());
    }

    static ProductDeletedEvent toDeletedEvent(ProductEntity entity, Clock clock) {
        Objects.requireNonNull(entity, "entity must not be null");

        return ProductDeletedEvent.builder()
                .productId(entity.getId())
                .build();
    }
}
