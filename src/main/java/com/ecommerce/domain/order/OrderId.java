package com.ecommerce.domain.order;

import java.util.UUID;
import java.util.Objects;

/**
 * Value Object para OrderId.
 * - No tiene mutabilidad
 * - No tiene dependencias de frameworks
 * - Encapsula la lógica de identidad
 */
public class OrderId {
    private final String value;

    private OrderId(String value) {
        this.value = Objects.requireNonNull(value, "Order ID cannot be null");
    }

    public static OrderId generate() {
        return new OrderId(UUID.randomUUID().toString());
    }

    public static OrderId from(String value) {
        return new OrderId(value);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderId orderId = (OrderId) o;
        return Objects.equals(value, orderId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
