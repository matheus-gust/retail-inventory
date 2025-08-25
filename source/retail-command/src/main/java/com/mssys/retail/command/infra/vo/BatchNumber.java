package com.mssys.retail.command.infra.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Value
@Builder
@Embeddable
@NoArgsConstructor(force = true)
public class BatchNumber {
    @Column(name = "batch_number", length = 100)
    String value;

    public BatchNumber(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Batch number cannot be blank");
        this.value = value.trim().toUpperCase();
    }
    @Override public String toString() { return value; }
}
