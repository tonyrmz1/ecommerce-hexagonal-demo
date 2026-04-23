package com.ecommerce.application.usecases;

/**
 * Output después de confirmar y pagar.
 */
public class ConfirmAndPayOrderOutput {
    private final String orderId;
    private final String orderStatus;
    private final String transactionId;

    public ConfirmAndPayOrderOutput(String orderId, String orderStatus, String transactionId) {
        this.orderId = orderId;
        this.orderStatus = orderStatus;
        this.transactionId = transactionId;
    }

    public String getOrderId() { return orderId; }
    public String getOrderStatus() { return orderStatus; }
    public String getTransactionId() { return transactionId; }
}
