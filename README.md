# E-commerce Hexagonal Architecture

Implementación de una **arquitectura hexagonal (ports & adapters)** con Spring Boot 3.1 para un sistema de gestión de pedidos de e-commerce.

## 🎯 Objetivo

Demostrar cómo aplicar **clean architecture** en un proyecto Spring Boot real, manteniendo:
- **Dominio puro** (sin dependencias de frameworks)
- **Puertos** (interfaces de contratos)
- **Adaptadores** (implementaciones técnicas desacopladas)

## 📁 Estructura del Proyecto

```
src/main/java/com/ecommerce/
├── domain/                      # Dominio puro (sin Spring)
│   └── order/
│       ├── Order.java          # Entidad principal
│       ├── OrderItem.java       # Entidad anidada
│       ├── OrderId.java         # Value Object
│       ├── Money.java           # Value Object
│       └── OrderStatus.java     # Enum de estados
│
├── application/                 # Casos de uso y puertos
│   ├── ports/
│   │   ├── OrderRepository.java       # Puerto (interfaz)
│   │   ├── PaymentProcessor.java      # Puerto (interfaz)
│   │   ├── NotificationService.java   # Puerto (interfaz)
│   │   └── PaymentDto.java           # DTOs para puertos
│   │
│   └── usecases/
│       ├── CreateOrderUseCase.java              # Caso de uso
│       ├── AddItemToOrderUseCase.java           # Caso de uso
│       ├── ConfirmAndPayOrderUseCase.java       # Caso de uso
│       └── *Dto.java                           # DTOs Input/Output
│
├── adapters/                    # Adaptadores técnicos (Spring)
│   ├── rest/
│   │   └── OrderController.java      # Adapter de entrada (HTTP)
│   ├── persistence/
│   │   ├── OrderJpaEntity.java       # Entidad JPA
│   │   ├── OrderItemJpaEntity.java   # Entidad JPA anidada
│   │   ├── OrderJpaRepository.java   # Spring Data JPA
│   │   └── JpaOrderRepositoryAdapter.java  # Implementación del puerto
│   ├── payment/
│   │   └── FakePaymentProcessorAdapter.java  # Implementación del puerto
│   └── notification/
│       └── ConsoleNotificationAdapter.java   # Implementación del puerto
│
└── config/
    └── ApplicationConfig.java   # Inyección de dependencias Spring
```

## 🏗️ Arquitectura

### Capas

1. **Domain Layer** (Núcleo - Independiente)
   - Lógica pura de negocio
   - Value Objects: `Money`, `OrderId`
   - Entidades: `Order`, `OrderItem`
   - Estados: `OrderStatus`
   - **Sin dependencias** de Spring, JPA, REST, etc.

2. **Application Layer** (Orquestadores)
   - Casos de uso: `CreateOrderUseCase`, `AddItemToOrderUseCase`, etc.
   - Puertos (interfaces): `OrderRepository`, `PaymentProcessor`, etc.
   - DTOs Input/Output: Comunicación entre capas
   - **No contiene lógica de negocio**, solo orquestación

3. **Adapters Layer** (Técnico)
   - **Input Adapter**: `OrderController` (REST)
   - **Output Adapters**:
     - `JpaOrderRepositoryAdapter` (Persistencia JPA)
     - `FakePaymentProcessorAdapter` (Pagos simulados)
     - `ConsoleNotificationAdapter` (Notificaciones en consola)
   - Convertidores: Traducen entre dominio y tecnología

## 🔄 Flujo de una Petición

```
1. Cliente HTTP
    ↓
2. OrderController (Adapter REST)
    - Recibe POST /api/orders
    - Convierte JSON a DTO
    ↓
3. CreateOrderUseCase (Application)
    - Orquesta el caso de uso
    ↓
4. Order (Dominio)
    - Crea entidad con lógica pura
    ↓
5. OrderRepository (Puerto - interfaz)
    - Usa contrato abstracto
    ↓
6. JpaOrderRepositoryAdapter (Adapter - implementación)
    - Convierte Order → OrderJpaEntity
    - Persiste en BD
    ↓
7. Respuesta JSON al cliente
```

## 💡 Conceptos Clave

### Value Objects
Encapsulan la lógica de valores complejos:

```java
// Money: validación automática, operaciones seguras
Money price = Money.of(new BigDecimal("99.99"), "EUR");
Money total = price.multiply(new BigDecimal(2));
if (total.isGreaterThan(maxPrice)) { /* error */ }
```

### Entidades de Dominio
Contienen lógica de negocio, transiciones de estado:

```java
Order order = Order.create(customerId);
order.addItem(item);  // Validación: no duplicados
order.confirm();      // Cambio de estado: PENDING → CONFIRMED
order.pay();          // Cambio de estado: CONFIRMED → PAID
```

### Puertos (Interfaces)
El dominio **depende de abstracciones**, no de implementaciones:

```java
// Application usa puerto, no sabe cómo se persiste
public class CreateOrderUseCase {
    private final OrderRepository repository; // Puerto
    
    public void execute(CreateOrderInput input) {
        Order order = Order.create(input.getCustomerId());
        repository.save(order);  // Usa el contrato
    }
}
```

### Adaptadores
Traducen entre dominio y tecnología:

```java
// JPA ↔ Dominio
private OrderJpaEntity toPersistenceEntity(Order order) {
    OrderJpaEntity entity = new OrderJpaEntity(...);
    entity.setItems(order.getItems().stream()
        .map(this::toItemEntity)
        .collect(...));
    return entity;
}
```

## 🧪 Tests

### Test de Integración
Prueba el flujo completo sin mocks:

```bash
mvn test -Dtest=OrderIntegrationTest
```

**Lo que prueba:**
1. Crear orden → Verificar ID generado
2. Agregar items → Verificar total calculado
3. Pagar orden → Verificar cambios de estado
4. Validaciones → Verificar errores esperados

### Validaciones Incluidas
- ❌ No agregar items después de pagado
- ❌ No pagar orden vacía
- ❌ No duplicar productos en una orden
- ❌ Validación de dinero negativo

## 🔌 Cómo Cambiar Adaptadores

### De Fake Payment a Stripe

1. Crear adaptador:
```java
@Component
public class StripePaymentAdapter implements PaymentProcessor {
    @Override
    public PaymentResult processPayment(OrderId orderId, Money amount, String token) {
        // Llamar API Stripe
    }
}
```

2. Spring inyectará automáticamente (reemplaza FakePaymentProcessorAdapter)

### De Console Notifications a Sendgrid

1. Crear adaptador:
```java
@Component
public class SendgridNotificationAdapter implements NotificationService {
    @Override
    public void notifyOrderConfirmed(String customerId, String orderId) {
        // Enviar email via Sendgrid
    }
}
```

2. ¡Sin cambiar un solo line de código de dominio o casos de uso!

## 🚀 Ejecutar el Proyecto

### Prerequisitos
- Java 17+
- Maven 3.8+

### Compilar
```bash
mvn clean install
```

### Ejecutar
```bash
mvn spring-boot:run
```

La aplicación estará en `http://localhost:8080`

### Ejemplos de API

**Crear orden:**
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": "customer-123"}'
```

**Agregar item:**
```bash
curl -X POST http://localhost:8080/api/orders/{orderId}/items \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "prod-001",
    "productName": "Laptop",
    "quantity": 1,
    "unitPrice": 999.99,
    "currency": "EUR"
  }'
```

**Confirmar y pagar:**
```bash
curl -X POST http://localhost:8080/api/orders/{orderId}/confirm-and-pay \
  -H "Content-Type: application/json" \
  -d '{"paymentMethodToken": "pm_visa_4242"}'
```

## 📚 Principios Aplicados

| Principio | Cómo se aplica |
|-----------|---|
| **DDD** (Domain-Driven Design) | Lógica en entidades y value objects |
| **SOLID** | |
| - Single Responsibility | Cada clase tiene una única razón para cambiar |
| - Open/Closed | Abierta para nuevos adaptadores, cerrada para modificación |
| - Liskov Substitution | Los adaptadores son intercambiables |
| - Interface Segregation | Puertos específicos y mínimos |
| - Dependency Inversion | El código depende de puertos, no de implementaciones |
| **Hexagonal Architecture** | Dominio aislado, puertos definidos, adaptadores intercambiables |

## 🎓 Qué Aprendes Aquí

1. **Cómo estructurar un proyecto real** con arquitectura limpia
2. **Separación de concerns**: Dominio ≠ Aplicación ≠ Infraestructura
3. **Value Objects**: Por qué `Money` es mejor que `BigDecimal`
4. **Puertos y Adaptadores**: Cómo desacoplar la lógica de la tecnología
5. **Testing**: Cómo escribir tests que prueban la lógica, no los frameworks
6. **SOLID**: Cómo aplicarlo en la práctica, no en teoría

## 🔮 Próximos Pasos

1. Agregar casos de uso más complejos (envío, devoluciones)
2. Implementar adaptador real de Stripe
3. Agregar notificaciones por email con Sendgrid
4. Implementar repositorio con búsquedas complejas
5. Agregar eventos de dominio (Order Created, Order Paid, etc.)
6. Tests unitarios del dominio
7. Tests de contrato para los puertos

## 📖 Referencias

- **Clean Architecture** by Robert C. Martin
- **Domain-Driven Design** by Eric Evans
- **Hexagonal Architecture** by Alistair Cockburn
- Spring Boot Documentation

---

**Autor**: Tony (en el viaje de mejorar como software developer 🚀)
