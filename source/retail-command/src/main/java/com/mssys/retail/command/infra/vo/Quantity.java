package com.mssys.retail.command.infra.vo;

import jakarta.persistence.*;
import lombok.*;

@Value
@Builder
@Embeddable
@NoArgsConstructor(force = true)
public class Quantity {
    @Column(name = "value")
    int value;

    public Quantity(int value) {
        if (value < 0) throw new IllegalArgumentException("Quantity cannot be negative");
        this.value = value;
    }

    public Quantity add(int amount) { return new Quantity(this.value + amount); }
    public Quantity subtract(int amount) {
        int res = this.value - amount;
        if (res < 0) throw new IllegalStateException("Quantity cannot go below zero");
        return new Quantity(res);
    }
    public Quantity theBigger(Quantity other) { return this.value >= other.value ? this : other; }
    public Quantity theLower(Quantity other) { return this.value <= other.value ? this : other; }
    public boolean isBigger(Quantity other) { return this.value > other.value; }
    public boolean isLower(Quantity other) { return this.value < other.value; }
}
