package com.ecommerce.domain.order;

/**
 * Estados de una orden.
 * Define las transiciones válidas en el método Order.
 */
public enum OrderStatus {
    PENDING,      // Creada pero no confirmada
    CONFIRMED,    // Cliente ha confirmado
    PAID,         // Pago procesado
    SHIPPED,      // Enviada al cliente
    DELIVERED,    // Entregada
    CANCELLED     // Cancelada
}
