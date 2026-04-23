package com.ecommerce.adapters.persistence;

import com.ecommerce.domain.order.OrderStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad JPA para la persistencia de órdenes.
 * 
 * IMPORTANTE: Esta clase NO es la entidad de dominio Order.
 * Es un adaptador (técnico) para la persistencia.
 * 
 * Separar la entidad JPA del dominio es crucial porque:
 * - El dominio no debe depender de frameworks
 * - La BD puede cambiar sin afectar la lógica de negocio
 * - Las relaciones en JPA pueden ser diferentes a las del dominio
 */
@Entity
@Table(name = "orders")
public class OrderJpaEntity {
    
    @Id
    @Column(name = "id")
    private String id;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    @Column(name = "currency", nullable = false)
    private String currency;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_updated_at", nullable = false)
    private LocalDateTime lastUpdatedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<OrderItemJpaEntity> items = new java.util.ArrayList<>();

    // Constructor vacío para JPA
    protected OrderJpaEntity() {}

    public OrderJpaEntity(String id, String customerId, OrderStatus status,
                        BigDecimal totalAmount, String currency,
                        LocalDateTime createdAt, LocalDateTime lastUpdatedAt) {
        this.id = id;
        this.customerId = customerId;
        this.status = status;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.createdAt = createdAt;
        this.lastUpdatedAt = lastUpdatedAt;
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getLastUpdatedAt() { return lastUpdatedAt; }
    public void setLastUpdatedAt(LocalDateTime lastUpdatedAt) { this.lastUpdatedAt = lastUpdatedAt; }

    public java.util.List<OrderItemJpaEntity> getItems() { return items; }
    public void setItems(java.util.List<OrderItemJpaEntity> items) { this.items = items; }
}
