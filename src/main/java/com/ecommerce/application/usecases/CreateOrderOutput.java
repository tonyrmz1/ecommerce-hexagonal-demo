package com.ecommerce.application.usecases;

/**
 * Output después de crear una orden.
 */
public class CreateOrderOutput {
    private final String orderId;

    public CreateOrderOutput(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderId() {
        return orderId;
    }
}
