package com.ecommerce.application.ports;

import com.ecommerce.domain.order.Order;
import com.ecommerce.domain.order.OrderId;

import java.util.Optional;

/**
 * Puerto (output port) para la persistencia de órdenes.
 * Define el contrato que CUALQUIER adaptador de persistencia debe cumplir.
 * 
 * El dominio no conoce de Spring Data JPA ni de ninguna BD.
 * Solo sabe que puede guardar y recuperar órdenes a través de este puerto.
 */
public interface OrderRepository {
    
    void save(Order order);
    
    Optional<Order> findById(OrderId orderId);
    
    void delete(OrderId orderId);
}
