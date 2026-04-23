package com.ecommerce.adapters.persistence;

import com.ecommerce.application.ports.OrderRepository;
import com.ecommerce.domain.order.*;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador de salida (Output Adapter).
 * Implementa el puerto OrderRepository usando Spring Data JPA.
 * 
 * CRUCIAL: Este adaptador traduce entre:
 * - Modelo de dominio (Order, OrderItem, Money)
 * - Modelo de persistencia (OrderJpaEntity, OrderItemJpaEntity)
 * 
 * El dominio NUNCA ve JPA. El adaptador es la frontera.
 */
@Component
public class JpaOrderRepositoryAdapter implements OrderRepository {
    
    private final OrderJpaRepository jpaRepository;

    public JpaOrderRepositoryAdapter(OrderJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Order order) {
        OrderJpaEntity entity = toPersistenceEntity(order);
        jpaRepository.save(entity);
    }

    @Override
    public Optional<Order> findById(OrderId orderId) {
        return jpaRepository.findById(orderId.getValue())
            .map(this::toDomainEntity);
    }

    @Override
    public void delete(OrderId orderId) {
        jpaRepository.deleteById(orderId.getValue());
    }

    /**
     * Convierte una entidad de dominio (Order) a una entidad de persistencia.
     */
    private OrderJpaEntity toPersistenceEntity(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity(
            order.getId().getValue(),
            order.getCustomerId(),
            order.getStatus(),
            order.getTotalAmount().getAmount(),
            order.getTotalAmount().getCurrency(),
            order.getCreatedAt(),
            order.getLastUpdatedAt()
        );

        // Convertir items
        List<OrderItemJpaEntity> itemEntities = order.getItems().stream()
            .map(item -> {
                OrderItemJpaEntity itemEntity = new OrderItemJpaEntity(
                    item.getProductId(),
                    item.getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice().getAmount(),
                    item.getUnitPrice().getCurrency()
                );
                itemEntity.setOrder(entity);
                return itemEntity;
            })
            .toList();

        entity.setItems(itemEntities);
        return entity;
    }

    /**
     * Convierte una entidad de persistencia (OrderJpaEntity) a una entidad de dominio.
     */
    private Order toDomainEntity(OrderJpaEntity entity) {
        // Reconstruct domain items
        List<OrderItem> domainItems = entity.getItems().stream()
            .map(itemEntity -> OrderItem.create(
                itemEntity.getProductId(),
                itemEntity.getProductName(),
                itemEntity.getQuantity(),
                Money.of(itemEntity.getUnitPrice(), itemEntity.getCurrency())
            ))
            .toList();

        // Reconstruct domain order
        return Order.restore(
            OrderId.from(entity.getId()),
            entity.getCustomerId(),
            domainItems,
            entity.getStatus(),
            Money.of(entity.getTotalAmount(), entity.getCurrency()),
            entity.getCreatedAt(),
            entity.getLastUpdatedAt()
        );
    }
}
