package com.ecommerce.application.usecases;

/**
 * Input para crear una orden.
 */
public class CreateOrderInput {
    private final String customerId;

    public CreateOrderInput(String customerId) {
        this.customerId = customerId;
    }

    public String getCustomerId() {
        return customerId;
    }
}

