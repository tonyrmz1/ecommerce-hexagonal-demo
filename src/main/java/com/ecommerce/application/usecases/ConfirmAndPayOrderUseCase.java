package com.ecommerce.application.usecases;

import com.ecommerce.application.ports.NotificationService;
import com.ecommerce.application.ports.OrderRepository;
import com.ecommerce.application.ports.PaymentProcessor;
import com.ecommerce.application.ports.PaymentResultDto;
import com.ecommerce.domain.order.Order;
import com.ecommerce.domain.order.OrderId;
import java.util.Objects;

/**
 * Caso de uso: Confirmar pago de una orden.
 * 
 * Responsabilidades:
 * - Recuperar la orden
 * - Cambiar su estado a CONFIRMED
 * - Procesar el pago a través del puerto PaymentProcessor
 * - Si es exitoso, cambiar a PAID
 * - Notificar al cliente
 * 
 * Nota: Aquí vemos cómo los puertos se inyectan y se usan.
 * El orden del dominio no conoce de Stripe, solo del puerto.
 */
public class ConfirmAndPayOrderUseCase {
    private final OrderRepository orderRepository;
    private final PaymentProcessor paymentProcessor;
    private final NotificationService notificationService;

    public ConfirmAndPayOrderUseCase(OrderRepository orderRepository,
                                    PaymentProcessor paymentProcessor,
                                    NotificationService notificationService) {
        this.orderRepository = Objects.requireNonNull(orderRepository);
        this.paymentProcessor = Objects.requireNonNull(paymentProcessor);
        this.notificationService = Objects.requireNonNull(notificationService);
    }

    public ConfirmAndPayOrderOutput execute(ConfirmAndPayOrderInput input) {
        // 1. Recuperar la orden
        OrderId orderId = OrderId.from(input.getOrderId());
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException(
                String.format("Order %s not found", input.getOrderId())
            ));

        // 2. Confirmar (lógica de dominio)
        order.confirm();

        // 3. Procesar pago (a través del puerto)
        PaymentResultDto paymentResult = paymentProcessor.processPayment(
            orderId,
            order.getTotalAmount(),
            input.getPaymentMethodToken()
        );

        if (!paymentResult.isSuccess()) {
            throw new PaymentFailedException(
                String.format("Payment failed: %s", paymentResult.getErrorMessage())
            );
        }

        // 4. Si pago exitoso, marcar orden como PAID (lógica de dominio)
        order.pay();

        // 5. Persistir cambios
        orderRepository.save(order);

        // 6. Notificar (a través del puerto)
        notificationService.notifyOrderConfirmed(order.getCustomerId(), orderId.getValue());
        notificationService.notifyPaymentProcessed(order.getCustomerId(), orderId.getValue());

        // 7. Retornar resultado
        return new ConfirmAndPayOrderOutput(
            orderId.getValue(),
            order.getStatus().toString(),
            paymentResult.getTransactionId()
        );
    }

    public static class PaymentFailedException extends RuntimeException {
        public PaymentFailedException(String message) {
            super(message);
        }
    }
}
