package com.ecommerce.application.usecases;

import java.math.BigDecimal;

/**
 * Input para agregar un item a una orden.
 */
public class AddItemToOrderInput {
    private final String orderId;
    private final String productId;
    private final String productName;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final String currency;

    public AddItemToOrderInput(String orderId, String productId, String productName,
                             int quantity, BigDecimal unitPrice, String currency) {
        this.orderId = orderId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.currency = currency;
    }

    public String getOrderId() { return orderId; }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public String getCurrency() { return currency; }
}

