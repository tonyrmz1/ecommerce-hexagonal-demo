package com.ecommerce.application.usecases;

import com.ecommerce.application.ports.OrderRepository;
import com.ecommerce.domain.order.Money;
import com.ecommerce.domain.order.Order;
import com.ecommerce.domain.order.OrderId;
import com.ecommerce.domain.order.OrderItem;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Caso de uso: Agregar un item a una orden existente.
 */
public class AddItemToOrderUseCase {
    private final OrderRepository orderRepository;

    public AddItemToOrderUseCase(OrderRepository orderRepository) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "OrderRepository cannot be null");
    }

    public AddItemToOrderOutput execute(AddItemToOrderInput input) {
        // 1. Recuperar la orden desde la BD
        OrderId orderId = OrderId.from(input.getOrderId());
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException(
                String.format("Order %s not found", input.getOrderId())
            ));

        // 2. Crear el item (lógica de dominio)
        Money unitPrice = Money.of(input.getUnitPrice(), input.getCurrency());
        OrderItem item = OrderItem.create(
            input.getProductId(),
            input.getProductName(),
            input.getQuantity(),
            unitPrice
        );

        // 3. Agregar el item (lógica de dominio de Order)
        order.addItem(item);

        // 4. Persistir los cambios
        orderRepository.save(order);

        // 5. Retornar resultado
        return new AddItemToOrderOutput(
            orderId.getValue(),
            order.getTotalAmount().getAmount(),
            order.getItems().size()
        );
    }
}
