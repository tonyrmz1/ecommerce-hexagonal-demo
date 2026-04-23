package com.ecommerce.adapters.rest;

import com.ecommerce.application.usecases.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Controlador REST (Adapter de entrada / Input Adapter).
 * 
 * Responsabilidades:
 * - Recibir peticiones HTTP
 * - Convertir datos HTTP a DTOs de casos de uso
 * - Invocar los casos de uso
 * - Convertir resultados a respuestas HTTP
 * 
 * IMPORTANTE:
 * - El controlador NO contiene lógica de negocio
 * - Ni siquiera conoce la entidad Order
 * - Solo habla con los casos de uso a través de sus DTOs
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final AddItemToOrderUseCase addItemToOrderUseCase;
    private final ConfirmAndPayOrderUseCase confirmAndPayOrderUseCase;

    public OrderController(CreateOrderUseCase createOrderUseCase,
                          AddItemToOrderUseCase addItemToOrderUseCase,
                          ConfirmAndPayOrderUseCase confirmAndPayOrderUseCase) {
        this.createOrderUseCase = Objects.requireNonNull(createOrderUseCase);
        this.addItemToOrderUseCase = Objects.requireNonNull(addItemToOrderUseCase);
        this.confirmAndPayOrderUseCase = Objects.requireNonNull(confirmAndPayOrderUseCase);
    }

    /**
     * POST /api/orders
     * Crear una nueva orden.
     */
    @PostMapping
    public ResponseEntity<CreateOrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
        CreateOrderInput input = new CreateOrderInput(request.customerId);
        CreateOrderOutput output = createOrderUseCase.execute(input);
        
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(new CreateOrderResponse(output.getOrderId()));
    }

    /**
     * POST /api/orders/{orderId}/items
     * Agregar un item a una orden.
     */
    @PostMapping("/{orderId}/items")
    public ResponseEntity<AddItemResponse> addItem(
            @PathVariable String orderId,
            @RequestBody AddItemRequest request) {
        
        AddItemToOrderInput input = new AddItemToOrderInput(
            orderId,
            request.productId,
            request.productName,
            request.quantity,
            request.unitPrice,
            request.currency
        );

        AddItemToOrderOutput output = addItemToOrderUseCase.execute(input);

        return ResponseEntity.ok(new AddItemResponse(
            output.getOrderId(),
            output.getTotalAmount(),
            output.getItemCount()
        ));
    }

    /**
     * POST /api/orders/{orderId}/confirm-and-pay
     * Confirmar una orden y procesar el pago.
     */
    @PostMapping("/{orderId}/confirm-and-pay")
    public ResponseEntity<ConfirmAndPayResponse> confirmAndPay(
            @PathVariable String orderId,
            @RequestBody ConfirmAndPayRequest request) {
        
        ConfirmAndPayOrderInput input = new ConfirmAndPayOrderInput(
            orderId,
            request.paymentMethodToken
        );

        ConfirmAndPayOrderOutput output = confirmAndPayOrderUseCase.execute(input);

        return ResponseEntity.ok(new ConfirmAndPayResponse(
            output.getOrderId(),
            output.getOrderStatus(),
            output.getTransactionId()
        ));
    }

    /**
     * Manejo global de excepciones.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(IllegalArgumentException e) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse("NOT_FOUND", e.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleInvalidState(IllegalStateException e) {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse("INVALID_STATE", e.getMessage()));
    }

    @ExceptionHandler(ConfirmAndPayOrderUseCase.PaymentFailedException.class)
    public ResponseEntity<ErrorResponse> handlePaymentFailed(
            ConfirmAndPayOrderUseCase.PaymentFailedException e) {
        return ResponseEntity
            .status(HttpStatus.PAYMENT_REQUIRED)
            .body(new ErrorResponse("PAYMENT_FAILED", e.getMessage()));
    }

    // ========== Request/Response DTOs ==========

    public static class CreateOrderRequest {
        public String customerId;
    }

    public static class CreateOrderResponse {
        public String orderId;

        public CreateOrderResponse(String orderId) {
            this.orderId = orderId;
        }
    }

    public static class AddItemRequest {
        public String productId;
        public String productName;
        public int quantity;
        public BigDecimal unitPrice;
        public String currency;
    }

    public static class AddItemResponse {
        public String orderId;
        public BigDecimal totalAmount;
        public int itemCount;

        public AddItemResponse(String orderId, BigDecimal totalAmount, int itemCount) {
            this.orderId = orderId;
            this.totalAmount = totalAmount;
            this.itemCount = itemCount;
        }
    }

    public static class ConfirmAndPayRequest {
        public String paymentMethodToken;
    }

    public static class ConfirmAndPayResponse {
        public String orderId;
        public String orderStatus;
        public String transactionId;

        public ConfirmAndPayResponse(String orderId, String orderStatus, String transactionId) {
            this.orderId = orderId;
            this.orderStatus = orderStatus;
            this.transactionId = transactionId;
        }
    }

    public static class ErrorResponse {
        public String code;
        public String message;

        public ErrorResponse(String code, String message) {
            this.code = code;
            this.message = message;
        }
    }
}
