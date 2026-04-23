package com.ecommerce.application.usecases;

import java.math.BigDecimal; /**
 * Output después de agregar un item.
 */
public class AddItemToOrderOutput {
    private final String orderId;
    private final BigDecimal totalAmount;
    private final int itemCount;

    public AddItemToOrderOutput(String orderId, BigDecimal totalAmount, int itemCount) {
        this.orderId = orderId;
        this.totalAmount = totalAmount;
        this.itemCount = itemCount;
    }

    public String getOrderId() { return orderId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public int getItemCount() { return itemCount; }
}
