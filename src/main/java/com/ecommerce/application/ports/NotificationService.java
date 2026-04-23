package com.ecommerce.application.ports;

/**
 * Puerto (output port) para enviar notificaciones.
 * El dominio no conoce de Email, Slack, SMS, etc.
 */
public interface NotificationService {
    
    void notifyOrderConfirmed(String customerId, String orderId);
    
    void notifyPaymentProcessed(String customerId, String orderId);
    
    void notifyOrderShipped(String customerId, String orderId, String trackingNumber);
    
    void notifyOrderDelivered(String customerId, String orderId);
    
    void notifyOrderCancelled(String customerId, String orderId, String reason);
}
