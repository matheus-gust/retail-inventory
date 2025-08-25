package com.mssys.retail.query.infra.projector.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.mssys.retail.query.domain.model.ProductView;
import com.mssys.retail.query.infra.projector.BaseProjector;
import com.mssys.retail.query.infra.projector.ProductProjector;
import com.mssys.retail.query.infra.persistence.repository.ProductViewJpa;
import com.mssys.retail.shared.events.ProductCreatedEvent;
import com.mssys.retail.shared.events.ProductDeletedEvent;
import com.mssys.retail.shared.events.ProductUpdatedEvent;
import com.mssys.retail.shared.exceptions.DomainException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProductProjectorImpl extends BaseProjector implements ProductProjector {

    private final ProductViewJpa productRepo;

    @Override
    @Transactional
    public void onProductCreated(JsonNode evt) {

        ProductCreatedEvent event = null;
        try {
            event = evt.isTextual()
                    ? om.readValue(evt.asText(), ProductCreatedEvent.class)
                    : om.treeToValue(evt, ProductCreatedEvent.class);
        } catch (JsonProcessingException e) {
            throw new DomainException("Falha ao serializar mensagem " + evt.asText());
        }

        UUID id = event.getProductId();

        ProductView v = productRepo.findById(id).orElseGet(() ->
                ProductView.builder().id(id).build());

        v.setSku(event.getSku());
        v.setName(event.getName());
        v.setDescription(event.getModel());
        v.setCategory(event.getCategory());
        v.setBrand(event.getBrand());
        v.setModel(event.getModel());

        v.setEan(event.getEan());

        v.setPriceAmount(event.getPrice());
        v.setPriceCurrency("BRL");

        productRepo.save(v);
    }

    @Override
    @Transactional
    public void onProductUpdated(JsonNode evt) {

        ProductUpdatedEvent event = null;
        try {
            event = evt.isTextual()
                    ? om.readValue(evt.asText(), ProductUpdatedEvent.class)
                    : om.treeToValue(evt, ProductUpdatedEvent.class);
        } catch (JsonProcessingException e) {
            throw new DomainException("Falha ao serializar mensagem " + evt.asText());
        }

        UUID id = event.getProductId();

        ProductView v = (id != null ? productRepo.findById(id).orElse(null) : null);
        if (v == null) {
            String sku = event.getSku();
            v = (sku != null ? productRepo.findBySku(sku).orElse(null) : null);
        }
        if (v == null) {
            v = ProductView.builder()
                    .id(id != null ? id : UUID.randomUUID())
                    .sku(event.getSku())
                    .build();
        }

        v.setSku(event.getSku());
        v.setName(event.getName());
        v.setDescription(event.getModel());
        v.setCategory(event.getCategory());
        v.setBrand(event.getBrand());
        v.setModel(event.getModel());
        v.setEan(event.getEan());
        BigDecimal amount = event.getPrice();
        if (amount != null) v.setPriceAmount(amount);
        String currency = "BRL";
        v.setPriceCurrency(currency);

        productRepo.save(v);
    }

    @Override
    public void onProductDeleted(JsonNode evt) {
        ProductDeletedEvent event = null;
        try {
            event = evt.isTextual()
                    ? om.readValue(evt.asText(), ProductDeletedEvent.class)
                    : om.treeToValue(evt, ProductDeletedEvent.class);
        } catch (JsonProcessingException e) {
            throw new DomainException("Falha ao serializar mensagem " + evt.asText());
        }

        UUID id = event.getProductId();
        Optional<ProductView> v = productRepo.findById(id);
        if(v.isPresent()) {
            this.productRepo.delete(v.get());
        }
    }
}
