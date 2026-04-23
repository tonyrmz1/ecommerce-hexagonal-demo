package com.ecommerce.application.usecases;

import com.ecommerce.application.ports.OrderRepository;
import com.ecommerce.domain.order.Order;
import java.util.Objects;

/**
 * Caso de uso: Crear una nueva orden.
 * 
 * Responsabilidades:
 * - Crear la entidad Order (lógica de dominio)
 * - Persistirla a través del puerto OrderRepository
 * - Retornar el ID generado
 * 
 * Nota: Los casos de uso SON los orquestadores del dominio.
 * Contienen lógica de aplicación, pero no lógica de negocio.
 */
public class CreateOrderUseCase {
    private final OrderRepository orderRepository;

    public CreateOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "OrderRepository cannot be null");
    }

    public CreateOrderOutput execute(CreateOrderInput input) {
        // 1. Crear la entidad (lógica de dominio pura)
        Order order = Order.create(input.getCustomerId());

        // 2. Persistir (a través del puerto, no del framework)
        orderRepository.save(order);

        // 3. Retornar resultado
        return new CreateOrderOutput(order.getId().getValue());
    }
}
