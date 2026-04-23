package com.ecommerce.domain.order;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Entidad Order.
 * - Es mutable pero solo a través de métodos de negocio
 * - Contiene toda la lógica de validación y transiciones de estado
 * - No depende de frameworks ni de la persistencia
 */
public class Order {
    private final OrderId id;
    private final String customerId;
    private final List<OrderItem> items;
    private OrderStatus status;
    private Money totalAmount;
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdatedAt;

    private Order(OrderId id, String customerId, LocalDateTime createdAt) {
        this.id = Objects.requireNonNull(id);
        this.customerId = Objects.requireNonNull(customerId);
        this.items = new ArrayList<>();
        this.status = OrderStatus.PENDING;
        this.totalAmount = Money.zero();
        this.createdAt = createdAt;
        this.lastUpdatedAt = createdAt;
    }

    // Factory method
    public static Order create(String customerId) {
        return new Order(OrderId.generate(), customerId, LocalDateTime.now());
    }

    public static Order restore(OrderId id, String customerId, List<OrderItem> items, 
                                OrderStatus status, Money totalAmount, 
                                LocalDateTime createdAt, LocalDateTime lastUpdatedAt) {
        Order order = new Order(id, customerId, createdAt);
        order.items.addAll(items);
        order.status = status;
        order.totalAmount = totalAmount;
        order.lastUpdatedAt = lastUpdatedAt;
        return order;
    }

    // Métodos de negocio
    public void addItem(OrderItem item) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                String.format("Cannot add items to order in status: %s", status)
            );
        }
        
        // Validar que no haya duplicado
        if (items.stream().anyMatch(i -> i.getProductId().equals(item.getProductId()))) {
            throw new IllegalArgumentException(
                String.format("Product %s already exists in order", item.getProductId())
            );
        }

        items.add(item);
        recalculateTotal();
    }

    public void removeItem(String productId) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                String.format("Cannot remove items from order in status: %s", status)
            );
        }
        
        items.removeIf(item -> item.getProductId().equals(productId));
        recalculateTotal();
    }

    public void confirm() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Only PENDING orders can be confirmed");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot confirm an empty order");
        }
        this.status = OrderStatus.CONFIRMED;
        this.lastUpdatedAt = LocalDateTime.now();
    }

    public void pay() {
        if (status != OrderStatus.CONFIRMED) {
            throw new IllegalStateException(
                String.format("Only CONFIRMED orders can be paid. Current status: %s", status)
            );
        }
        this.status = OrderStatus.PAID;
        this.lastUpdatedAt = LocalDateTime.now();
    }

    public void ship() {
        if (status != OrderStatus.PAID) {
            throw new IllegalStateException(
                String.format("Only PAID orders can be shipped. Current status: %s", status)
            );
        }
        this.status = OrderStatus.SHIPPED;
        this.lastUpdatedAt = LocalDateTime.now();
    }

    public void deliver() {
        if (status != OrderStatus.SHIPPED) {
            throw new IllegalStateException(
                String.format("Only SHIPPED orders can be delivered. Current status: %s", status)
            );
        }
        this.status = OrderStatus.DELIVERED;
        this.lastUpdatedAt = LocalDateTime.now();
    }

    public void cancel() {
        if (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED) {
            throw new IllegalStateException(
                String.format("Cannot cancel order in status: %s", status)
            );
        }
        this.status = OrderStatus.CANCELLED;
        this.lastUpdatedAt = LocalDateTime.now();
    }

    private void recalculateTotal() {
        this.totalAmount = items.stream()
            .map(OrderItem::getSubtotal)
            .reduce(Money.zero(), Money::add);
    }

    // Getters (immutables)
    public OrderId getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Money getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(id, order.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
