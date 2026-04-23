package com.ecommerce.adapters.payment;

import com.ecommerce.application.ports.PaymentProcessor;
import com.ecommerce.application.ports.PaymentResultDto;
import com.ecommerce.application.ports.PaymentStatus;
import com.ecommerce.domain.order.Money;
import com.ecommerce.domain.order.OrderId;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Adaptador FAKE para PaymentProcessor.
 * Simula pagos sin hacer llamadas reales a Stripe/PayPal.
 * 
 * Útil para desarrollo, testing y demos.
 * En producción, se reemplazaría por StripePaymentAdapter o similar.
 */
@Component
public class FakePaymentProcessorAdapter implements PaymentProcessor {
    
    private final Map<String, PaymentStatus> paymentStatusMap = new HashMap<>();

    @Override
    public PaymentResultDto processPayment(OrderId orderId, Money amount, String paymentMethodToken) {
        // Simular validación del token
        if (paymentMethodToken == null || paymentMethodToken.isEmpty()) {
            return PaymentResultDto.failure("Invalid payment method token");
        }

        // Simular un 10% de fallos (para testing)
        if (Math.random() < 0.1) {
            return PaymentResultDto.failure("Payment gateway temporarily unavailable");
        }

        // Generar ID de transacción fake
        String transactionId = "txn_" + UUID.randomUUID().toString();
        
        // Simular guardado de estado
        paymentStatusMap.put(transactionId, PaymentStatus.COMPLETED);

        System.out.println(String.format(
            "[FAKE PAYMENT] Processed payment for Order %s: %s (Transaction: %s)",
            orderId.getValue(), amount, transactionId
        ));

        return PaymentResultDto.success(transactionId);
    }

    @Override
    public PaymentResultDto refund(OrderId orderId, String transactionId, Money amount) {
        if (!paymentStatusMap.containsKey(transactionId)) {
            return PaymentResultDto.failure("Transaction not found");
        }

        String refundId = "refund_" + UUID.randomUUID().toString();
        paymentStatusMap.put(refundId, PaymentStatus.REFUNDED);

        System.out.println(String.format(
            "[FAKE REFUND] Refunded %s for Order %s (Original Transaction: %s)",
            amount, orderId.getValue(), transactionId
        ));

        return PaymentResultDto.success(refundId);
    }

    @Override
    public PaymentStatus getPaymentStatus(String transactionId) {
        return paymentStatusMap.getOrDefault(transactionId, PaymentStatus.PENDING);
    }
}
