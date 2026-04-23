// EJEMPLO 1: Cambiar de Fake Payment a Stripe Payment
// SIN CAMBIAR NI UNA LÍNEA DEL DOMINIO

// ============ HOY - FAKE PAYMENT ============

// AdapterLayer/payment/FakePaymentProcessorAdapter.java
@Component
public class FakePaymentProcessorAdapter implements PaymentProcessor {
    @Override
    public PaymentResult processPayment(OrderId orderId, Money amount, String token) {
        System.out.println("[FAKE] Pagando " + amount);
        return PaymentResult.success("txn_fake_123");
    }
}

// ============ MAÑANA - STRIPE PAYMENT (sin cambiar dominio) ============

// Paso 1: Crear el adaptador Stripe
@Component
public class StripePaymentProcessorAdapter implements PaymentProcessor {
    
    private final StripeClient stripeClient;
    
    public StripePaymentProcessorAdapter(StripeClient stripeClient) {
        this.stripeClient = stripeClient;
    }
    
    @Override
    public PaymentResult processPayment(OrderId orderId, Money amount, String token) {
        try {
            ChargeRequest request = new ChargeRequest()
                .setAmount((int) (amount.getAmount().doubleValue() * 100))
                .setCurrency(amount.getCurrency())
                .setDescription("Order: " + orderId.getValue())
                .setSource(token);
            
            Charge charge = stripeClient.charge(request);
            
            if (charge.isPaid()) {
                return PaymentResult.success(charge.getId());
            } else {
                return PaymentResult.failure("Charge not paid");
            }
        } catch (StripeException e) {
            return PaymentResult.failure(e.getMessage());
        }
    }
    
    @Override
    public PaymentResult refund(OrderId orderId, String transactionId, Money amount) {
        try {
            Charge charge = stripeClient.retrieveCharge(transactionId);
            Refund refund = charge.refund();
            
            if (refund.getStatus().equals("succeeded")) {
                return PaymentResult.success(refund.getId());
            } else {
                return PaymentResult.failure("Refund failed");
            }
        } catch (StripeException e) {
            return PaymentResult.failure(e.getMessage());
        }
    }
    
    @Override
    public PaymentStatus getPaymentStatus(String transactionId) {
        try {
            Charge charge = stripeClient.retrieveCharge(transactionId);
            if (charge.isPaid()) {
                return PaymentStatus.COMPLETED;
            } else if (charge.getFailureMessage() != null) {
                return PaymentStatus.FAILED;
            }
            return PaymentStatus.PENDING;
        } catch (StripeException e) {
            return PaymentStatus.PENDING;
        }
    }
}

// Paso 2: ¡LISTO! Spring detectará ambas implementaciones.
// Puedes elegir cuál usar en application.properties:
// spring.main.primary=stripePaymentProcessorAdapter

// Caso de Uso: ¡Sin cambios!
public class ConfirmAndPayOrderUseCase {
    private final OrderRepository orderRepository;
    private final PaymentProcessor paymentProcessor;  // Misma interfaz
    
    // Spring inyectará StripePaymentProcessorAdapter automáticamente
    // El resto del código es IDÉNTICO
}

// ============ EJEMPLO 2: Cambiar de Console a Email Notifications ============

// HOY - Console
@Component
public class ConsoleNotificationAdapter implements NotificationService {
    @Override
    public void notifyOrderConfirmed(String customerId, String orderId) {
        System.out.println("[NOTIFICATION] Order confirmed: " + orderId);
    }
}

// MAÑANA - Email (sin cambiar el dominio)
@Component
public class SendgridEmailNotificationAdapter implements NotificationService {
    
    private final SendGridClient sendGridClient;
    private final EmailTemplateService emailService;
    
    public SendgridEmailNotificationAdapter(SendGridClient sendGridClient,
                                          EmailTemplateService emailService) {
        this.sendGridClient = sendGridClient;
        this.emailService = emailService;
    }
    
    @Override
    public void notifyOrderConfirmed(String customerId, String orderId) {
        try {
            String emailBody = emailService.renderTemplate("order-confirmed", 
                Map.of("orderId", orderId));
            
            Email email = new Email("noreply@ecommerce.com");
            email.addTo(getCustomerEmail(customerId));
            email.setSubject("Tu orden ha sido confirmada");
            email.setHtml(emailBody);
            
            sendGridClient.send(email);
        } catch (Exception e) {
            System.err.println("Failed to send notification: " + e.getMessage());
        }
    }
    
    @Override
    public void notifyPaymentProcessed(String customerId, String orderId) {
        try {
            String emailBody = emailService.renderTemplate("payment-processed",
                Map.of("orderId", orderId));
            
            Email email = new Email("noreply@ecommerce.com");
            email.addTo(getCustomerEmail(customerId));
            email.setSubject("Tu pago ha sido procesado");
            email.setHtml(emailBody);
            
            sendGridClient.send(email);
        } catch (Exception e) {
            System.err.println("Failed to send notification: " + e.getMessage());
        }
    }
    
    // Método auxiliar (en realidad iría a un puerto diferente)
    private String getCustomerEmail(String customerId) {
        // Buscar email del cliente
        return "customer@example.com";
    }
}

// Caso de Uso: ¡Sin cambios!
public class ConfirmAndPayOrderUseCase {
    private final NotificationService notificationService;  // Misma interfaz
    
    // Spring inyectará SendgridEmailNotificationAdapter automáticamente
    // El resto del código es IDÉNTICO
    notificationService.notifyOrderConfirmed(
        order.getCustomerId(), 
        orderId.getValue()
    );
}

// ============ EJEMPLO 3: Cambiar de H2 a PostgreSQL ============

// HOY - H2 (en memoria)
@Repository
public interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, String> {
}

// application.properties
// spring.datasource.url=jdbc:h2:mem:testdb

// MAÑANA - PostgreSQL (sin cambiar el dominio)

// application-production.properties
// spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce
// spring.datasource.username=postgres
// spring.datasource.password=****
// spring.jpa.database-platform=org.hibernate.dialect.PostgreSQL10Dialect

// El adaptador es IDÉNTICO:
@Repository
public interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, String> {
}

// application.properties (dev)
// spring.profiles.active=dev
// spring.datasource.url=jdbc:h2:mem:testdb

// El dominio, casos de uso, todo... ¡SIN CAMBIOS!

// ============ EJEMPLO 4: Agregar un Adaptador Nuevo (Slack) ============

// Supongamos que quieres AGREGAR notificaciones por Slack
// SIN ELIMINAR las de Email.

// Paso 1: Crear adaptador
@Component
public class SlackNotificationAdapter implements NotificationService {
    
    private final SlackClient slackClient;
    
    public SlackNotificationAdapter(SlackClient slackClient) {
        this.slackClient = slackClient;
    }
    
    @Override
    public void notifyOrderConfirmed(String customerId, String orderId) {
        Message message = Message.builder()
            .channel("#orders")
            .text(String.format("Order %s confirmed for customer %s", orderId, customerId))
            .build();
        
        slackClient.sendMessage(message);
    }
    
    // ... resto de métodos
}

// Paso 2: Crear un Adaptador Compuesto (decorator pattern)
@Component("compositeNotificationService")
public class CompositeNotificationAdapter implements NotificationService {
    
    private final NotificationService email;
    private final NotificationService slack;
    
    public CompositeNotificationAdapter(
            SendgridEmailNotificationAdapter email,
            SlackNotificationAdapter slack) {
        this.email = email;
        this.slack = slack;
    }
    
    @Override
    public void notifyOrderConfirmed(String customerId, String orderId) {
        email.notifyOrderConfirmed(customerId, orderId);
        slack.notifyOrderConfirmed(customerId, orderId);
    }
    
    @Override
    public void notifyPaymentProcessed(String customerId, String orderId) {
        email.notifyPaymentProcessed(customerId, orderId);
        slack.notifyPaymentProcessed(customerId, orderId);
    }
    
    // ... resto de métodos, todos llaman a ambos
}

// Paso 3: Inyectar el compuesto (sin tocar el caso de uso!)
public class ConfirmAndPayOrderUseCase {
    private final NotificationService notificationService;  // Recibe el composite
    
    // Ahora CADA notificación se envía a Email Y Slack
    // ¡Sin cambiar ni una línea del caso de uso!
}

// ============ EJEMPLO 5: Testing ============

// Test unitario del caso de uso (sin adaptadores reales)
public class ConfirmAndPayOrderUseCaseTest {
    
    @Test
    public void testPaymentFailed() {
        // Usar adaptadores mock
        OrderRepository mockRepository = mock(OrderRepository.class);
        PaymentProcessor mockPayment = mock(PaymentProcessor.class);
        NotificationService mockNotification = mock(NotificationService.class);
        
        // Configurar comportamiento esperado
        when(mockPayment.processPayment(any(), any(), any()))
            .thenReturn(PaymentResult.failure("Card declined"));
        
        // Ejecutar caso de uso
        ConfirmAndPayOrderUseCase useCase = 
            new ConfirmAndPayOrderUseCase(mockRepository, mockPayment, mockNotification);
        
        Order order = Order.create("customer-1");
        ConfirmAndPayOrderInput input = 
            new ConfirmAndPayOrderInput(order.getId().getValue(), "invalid_token");
        
        // Verificar que falla como se espera
        assertThrows(PaymentFailedException.class, 
            () -> useCase.execute(input));
    }
    
    @Test
    public void testNotificationSentOnSuccess() {
        // Usar adaptadores mock
        OrderRepository mockRepository = mock(OrderRepository.class);
        PaymentProcessor mockPayment = mock(PaymentProcessor.class);
        NotificationService mockNotification = mock(NotificationService.class);
        
        // Configurar comportamiento exitoso
        when(mockPayment.processPayment(any(), any(), any()))
            .thenReturn(PaymentResult.success("txn_123"));
        
        // ... ejecutar caso de uso ...
        
        // Verificar que la notificación se envió
        verify(mockNotification).notifyOrderConfirmed(any(), any());
        verify(mockNotification).notifyPaymentProcessed(any(), any());
    }
}

// ============ RESUMEN ============

/*
 * La magia de la Arquitectura Hexagonal:
 * 
 * 1. Cambias Fake → Stripe: Sin tocar dominio ✓
 * 2. Cambias Console → Email: Sin tocar dominio ✓
 * 3. Cambias H2 → PostgreSQL: Sin tocar dominio ✓
 * 4. Agregas Slack: Sin tocar nada ✓
 * 5. Testeas sin framework: Solo necesitas mocks ✓
 * 
 * TODO porque el dominio está AISLADO en el núcleo.
 * Los adaptadores son INTERCAMBIABLES.
 * Los puertos son el CONTRATO que nunca cambia.
 */
