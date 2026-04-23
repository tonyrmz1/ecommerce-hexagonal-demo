package com.ecommerce.application.usecases;

/**
 * Input para confirmar y pagar una orden.
 */
public class ConfirmAndPayOrderInput {
    private final String orderId;
    private final String paymentMethodToken;

    public ConfirmAndPayOrderInput(String orderId, String paymentMethodToken) {
        this.orderId = orderId;
        this.paymentMethodToken = paymentMethodToken;
    }

    public String getOrderId() { return orderId; }
    public String getPaymentMethodToken() { return paymentMethodToken; }
}

