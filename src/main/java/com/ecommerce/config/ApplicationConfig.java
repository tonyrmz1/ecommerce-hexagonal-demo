package com.ecommerce.config;

import com.ecommerce.application.ports.NotificationService;
import com.ecommerce.application.ports.OrderRepository;
import com.ecommerce.application.ports.PaymentProcessor;
import com.ecommerce.application.usecases.AddItemToOrderUseCase;
import com.ecommerce.application.usecases.ConfirmAndPayOrderUseCase;
import com.ecommerce.application.usecases.CreateOrderUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de Spring que wirea los puertos con los adaptadores.
 * 
 * Este archivo es donde se resuelven todas las dependencias.
 * Si quisieras cambiar de Stripe a PayPal, solo cambiarías aquí.
 * 
 * Nota: Los adaptadores están anotados con @Component,
 * así que Spring los detecta automáticamente.
 * Aquí solo configuramos los casos de uso.
 */
@Configuration
public class ApplicationConfig {

    /**
     * Caso de uso: Crear orden.
     * Inyecta el repositorio (que Spring resuelve automáticamente).
     */
    @Bean
    public CreateOrderUseCase createOrderUseCase(OrderRepository orderRepository) {
        return new CreateOrderUseCase(orderRepository);
    }

    /**
     * Caso de uso: Agregar item a orden.
     */
    @Bean
    public AddItemToOrderUseCase addItemToOrderUseCase(OrderRepository orderRepository) {
        return new AddItemToOrderUseCase(orderRepository);
    }

    /**
     * Caso de uso: Confirmar y pagar.
     * Inyecta los tres puertos principales.
     */
    @Bean
    public ConfirmAndPayOrderUseCase confirmAndPayOrderUseCase(
            OrderRepository orderRepository,
            PaymentProcessor paymentProcessor,
            NotificationService notificationService) {
        return new ConfirmAndPayOrderUseCase(orderRepository, paymentProcessor, notificationService);
    }
}
