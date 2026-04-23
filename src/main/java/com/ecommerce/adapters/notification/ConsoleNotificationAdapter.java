package com.ecommerce.adapters.notification;

import com.ecommerce.application.ports.NotificationService;
import org.springframework.stereotype.Component;

/**
 * Adaptador FAKE para NotificationService.
 * Imprime en consola en lugar de enviar emails/mensajes reales.
 * 
 * En producción se reemplazaría por SendgridNotificationAdapter, SlackNotificationAdapter, etc.
 */
@Component
public class ConsoleNotificationAdapter implements NotificationService {

    @Override
    public void notifyOrderConfirmed(String customerId, String orderId) {
        System.out.println(String.format(
            "[NOTIFICATION] Order confirmed - Customer: %s, Order: %s",
            customerId, orderId
        ));
    }

    @Override
    public void notifyPaymentProcessed(String customerId, String orderId) {
        System.out.println(String.format(
            "[NOTIFICATION] Payment processed - Customer: %s, Order: %s",
            customerId, orderId
        ));
    }

    @Override
    public void notifyOrderShipped(String customerId, String orderId, String trackingNumber) {
        System.out.println(String.format(
            "[NOTIFICATION] Order shipped - Customer: %s, Order: %s, Tracking: %s",
            customerId, orderId, trackingNumber
        ));
    }

    @Override
    public void notifyOrderDelivered(String customerId, String orderId) {
        System.out.println(String.format(
            "[NOTIFICATION] Order delivered - Customer: %s, Order: %s",
            customerId, orderId
        ));
    }

    @Override
    public void notifyOrderCancelled(String customerId, String orderId, String reason) {
        System.out.println(String.format(
            "[NOTIFICATION] Order cancelled - Customer: %s, Order: %s, Reason: %s",
            customerId, orderId, reason
        ));
    }
}
