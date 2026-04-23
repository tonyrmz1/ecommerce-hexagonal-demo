package com.ecommerce.integration;

import com.ecommerce.application.usecases.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test de integración que demuestra el flujo completo:
 * 1. Crear orden
 * 2. Agregar items
 * 3. Confirmar y pagar
 * 
 * Este test prueba toda la arquitectura sin mocks,
 * con la BD H2 en memoria.
 */
@SpringBootTest
class OrderIntegrationTest {

    @Autowired
    private CreateOrderUseCase createOrderUseCase;

    @Autowired
    private AddItemToOrderUseCase addItemToOrderUseCase;

    @Autowired
    private ConfirmAndPayOrderUseCase confirmAndPayOrderUseCase;

    @Test
    void testCompleteOrderFlow() {
        // 1. Crear orden
        CreateOrderInput createInput = new CreateOrderInput("customer-123");
        CreateOrderOutput createOutput = createOrderUseCase.execute(createInput);
        
        String orderId = createOutput.getOrderId();
        assertNotNull(orderId);
        System.out.println("✓ Orden creada: " + orderId);

        // 2. Agregar primer item
        AddItemToOrderInput addItemInput1 = new AddItemToOrderInput(
            orderId,
            "product-001",
            "Laptop",
            1,
            new BigDecimal("999.99"),
            "EUR"
        );
        AddItemToOrderOutput addItemOutput1 = addItemToOrderUseCase.execute(addItemInput1);
        assertEquals(1, addItemOutput1.getItemCount());
        assertEquals(new BigDecimal("999.99"), addItemOutput1.getTotalAmount());
        System.out.println("✓ Item 1 agregado: Laptop - €999.99");

        // 3. Agregar segundo item
        AddItemToOrderInput addItemInput2 = new AddItemToOrderInput(
            orderId,
            "product-002",
            "Mouse Inalámbrico",
            2,
            new BigDecimal("29.99"),
            "EUR"
        );
        AddItemToOrderOutput addItemOutput2 = addItemToOrderUseCase.execute(addItemInput2);
        assertEquals(2, addItemOutput2.getItemCount());
        assertEquals(new BigDecimal("1059.97"), addItemOutput2.getTotalAmount());
        System.out.println("✓ Item 2 agregado: Mouse Inalámbrico x2 - €59.98");
        System.out.println("✓ Total de orden: €" + addItemOutput2.getTotalAmount());

        // 4. Confirmar y pagar
        ConfirmAndPayOrderInput payInput = new ConfirmAndPayOrderInput(
            orderId,
            "pm_visa_4242" // Token fake para el adaptador fake
        );
        ConfirmAndPayOrderOutput payOutput = confirmAndPayOrderUseCase.execute(payInput);

        assertEquals("PAID", payOutput.getOrderStatus());
        assertNotNull(payOutput.getTransactionId());
        System.out.println("✓ Orden confirmada y pagada");
        System.out.println("✓ Transaction ID: " + payOutput.getTransactionId());
        System.out.println("✓ Estado final: " + payOutput.getOrderStatus());
    }

    @Test
    void testCannotAddItemAfterPayment() {
        // 1. Crear y pagar una orden
        CreateOrderInput createInput = new CreateOrderInput("customer-456");
        CreateOrderOutput createOutput = createOrderUseCase.execute(createInput);
        String orderId = createOutput.getOrderId();

        // Agregar item inicial
        AddItemToOrderInput addItemInput = new AddItemToOrderInput(
            orderId,
            "product-001",
            "Monitor",
            1,
            new BigDecimal("299.99"),
            "EUR"
        );
        addItemToOrderUseCase.execute(addItemInput);

        // Pagar
        ConfirmAndPayOrderInput payInput = new ConfirmAndPayOrderInput(
            orderId,
            "pm_visa_4242"
        );
        confirmAndPayOrderUseCase.execute(payInput);

        // 2. Intentar agregar item después del pago (debe fallar)
        AddItemToOrderInput addItemAfterPayInput = new AddItemToOrderInput(
            orderId,
            "product-002",
            "Teclado",
            1,
            new BigDecimal("89.99"),
            "EUR"
        );

        assertThrows(IllegalStateException.class, () -> {
            addItemToOrderUseCase.execute(addItemAfterPayInput);
        });

        System.out.println("✓ Validación correcta: no se puede agregar items después de pagado");
    }

    @Test
    void testCannotPayEmptyOrder() {
        // 1. Crear orden pero sin agregar items
        CreateOrderInput createInput = new CreateOrderInput("customer-789");
        CreateOrderOutput createOutput = createOrderUseCase.execute(createInput);
        String orderId = createOutput.getOrderId();

        // 2. Intentar pagar (debe fallar)
        ConfirmAndPayOrderInput payInput = new ConfirmAndPayOrderInput(
            orderId,
            "pm_visa_4242"
        );

        assertThrows(IllegalStateException.class, () -> {
            confirmAndPayOrderUseCase.execute(payInput);
        });

        System.out.println("✓ Validación correcta: no se puede pagar una orden vacía");
    }
}
