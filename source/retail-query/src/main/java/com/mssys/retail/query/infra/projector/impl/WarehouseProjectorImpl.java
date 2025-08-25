package com.mssys.retail.query.infra.projector.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.mssys.retail.query.domain.model.WarehouseView;
import com.mssys.retail.query.infra.projector.BaseProjector;
import com.mssys.retail.query.infra.projector.WarehouseProjector;
import com.mssys.retail.query.infra.persistence.repository.WarehouseViewJpa;
import com.mssys.retail.shared.events.WarehouseCreatedEvent;
import com.mssys.retail.shared.events.WarehouseDeletedEvent;
import com.mssys.retail.shared.events.WarehouseUpdatedEvent;
import com.mssys.retail.shared.exceptions.DomainException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class WarehouseProjectorImpl extends BaseProjector implements WarehouseProjector {

    private final WarehouseViewJpa warehouseRepo;

    @Override
    @Transactional
    public void onWarehouseCreated(JsonNode evt)  {

        WarehouseCreatedEvent event = null;
        try {
            event = evt.isTextual()
                    ? om.readValue(evt.asText(), WarehouseCreatedEvent.class)
                    : om.treeToValue(evt, WarehouseCreatedEvent.class);
        } catch (JsonProcessingException e) {
            throw new DomainException("Falha ao serializar mensagem " + evt.asText());
        }

        UUID id = event.getWarehouseId();

        WarehouseView v = warehouseRepo.findById(id).orElseGet(() ->
                WarehouseView.builder().id(id).build());

        v.setName(event.getName());
        v.setAddress(event.getStreet());
        v.setCity(event.getCity());
        v.setState(event.getState());
        v.setCountry(event.getCountry());
        v.setPostalCode(event.getPostalCode());

        v.setPhone(event.getPhone());

        warehouseRepo.save(v);
    }

    @Override
    @Transactional
    public void onWarehouseUpdated(JsonNode evt) {
        WarehouseUpdatedEvent event = null;
        try {
            event = evt.isTextual()
                    ? om.readValue(evt.asText(), WarehouseUpdatedEvent.class)
                    : om.treeToValue(evt, WarehouseUpdatedEvent.class);
        } catch (JsonProcessingException e) {
            throw new DomainException("Falha ao serializar mensagem " + evt.asText());
        }

        UUID id = event.getWarehouseId();

        WarehouseView v = warehouseRepo.findById(id)
                .orElseGet(() -> WarehouseView.builder().id(id).build());

        v.setName(event.getName());
        v.setAddress(event.getStreet());
        v.setCity(event.getCity());
        v.setState(event.getState());
        v.setCountry(event.getCountry());
        v.setPostalCode(event.getPostalCode());
        v.setPhone(event.getPhone());

        warehouseRepo.save(v);
    }

    @Override
    @Transactional
    public void onWarehouseDeleted(JsonNode evt) {
        WarehouseDeletedEvent event = null;
        try {
            event = evt.isTextual()
                    ? om.readValue(evt.asText(), WarehouseDeletedEvent.class)
                    : om.treeToValue(evt, WarehouseDeletedEvent.class);
        } catch (JsonProcessingException e) {
            throw new DomainException("Falha ao serializar mensagem " + evt.asText());
        }

        UUID id = event.getWarehouseId();

        Optional<WarehouseView> v = warehouseRepo.findById(id);

        if(v.isPresent()) {
            warehouseRepo.delete(v.get());
        }
    }
}
