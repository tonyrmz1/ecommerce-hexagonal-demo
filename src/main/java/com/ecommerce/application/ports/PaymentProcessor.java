package com.ecommerce.application.ports;

import com.ecommerce.domain.order.Money;
import com.ecommerce.domain.order.OrderId;

/**
 * Puerto (output port) para procesar pagos.
 * El dominio no conoce de Stripe, PayPal, etc.
 * Solo sabe que existe un procesador de pagos.
 */
public interface PaymentProcessor {
    
    PaymentResultDto processPayment(OrderId orderId, Money amount, String paymentMethodToken);
    
    PaymentResultDto refund(OrderId orderId, String transactionId, Money amount);
    
    PaymentStatus getPaymentStatus(String transactionId);
}
