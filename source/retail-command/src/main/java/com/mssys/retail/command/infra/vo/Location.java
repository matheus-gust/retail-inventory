package com.mssys.retail.command.infra.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Value
@Builder
@Embeddable
@NoArgsConstructor(force = true)
public class Location {
    @Column(name = "location", length = 100)
    String value;

    public Location(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Location cannot be blank");
        this.value = value.trim();
    }
    @Override public String toString() { return value; }
}
