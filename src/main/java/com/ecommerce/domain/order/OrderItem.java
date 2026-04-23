package com.ecommerce.domain.order;

import java.util.Objects;

/**
 * Entidad OrderItem (agregado anidado dentro de Order).
 * Representa un producto en una orden con cantidad y precio.
 */
public class OrderItem {
    private final String productId;
    private final String productName;
    private final int quantity;
    private final Money unitPrice;

    private OrderItem(String productId, String productName, int quantity, Money unitPrice) {
        this.productId = Objects.requireNonNull(productId);
        this.productName = Objects.requireNonNull(productName);
        this.quantity = validateQuantity(quantity);
        this.unitPrice = Objects.requireNonNull(unitPrice);
    }

    public static OrderItem create(String productId, String productName, int quantity, Money unitPrice) {
        return new OrderItem(productId, productName, quantity, unitPrice);
    }

    private static int validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        return quantity;
    }

    public Money getSubtotal() {
        return unitPrice.multiply(new java.math.BigDecimal(quantity));
    }

    // Getters
    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderItem that = (OrderItem) o;
        return Objects.equals(productId, that.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId);
    }

    @Override
    public String toString() {
        return String.format("%s (qty: %d, unit: %s)", productName, quantity, unitPrice);
    }
}
