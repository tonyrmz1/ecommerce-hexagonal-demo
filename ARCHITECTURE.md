# Guía Rápida: Arquitectura Hexagonal

## 🎯 Lo Más Importante a Recordar

### 1️⃣ El Dominio es el Rey
```
✅ CORRECTO - En el dominio
class Order {
    public void confirm() {
        if (status != PENDING) throw new Exception();
        this.status = CONFIRMED;
    }
}

❌ INCORRECTO - Reglas de negocio en el adaptador
@PostMapping("/{orderId}/confirm")
public void confirmOrder(@PathVariable String orderId) {
    Order order = repository.findById(orderId);
    order.setStatus("CONFIRMED");  // ¡Lógica en el adaptador!
}
```

### 2️⃣ Puertos = Interfaces, Adaptadores = Implementaciones
```
Puerto (Application Layer):
┌─────────────────────────┐
│ public interface        │
│ OrderRepository {       │
│   void save(Order);     │
│   Optional<Order>       │
│   findById(OrderId);    │
│ }                       │
└─────────────────────────┘

Adaptador (Adapter Layer):
┌──────────────────────────────┐
│ @Component                   │
│ public class                 │
│ JpaOrderRepositoryAdapter    │
│   implements OrderRepository │
│ {                            │
│   @Override                  │
│   public void save(Order) {  │
│     // Convertir + persistir │
│   }                          │
│ }                            │
└──────────────────────────────┘
```

### 3️⃣ Las 3 Reglas de Oro

**Regla 1: El dominio NO depende de nada**
```
❌ NO hacer:
class Order {
    @Column
    private BigDecimal total;  // JPA annotation!
    
    public void save() {
        // jdbcTemplate.update(...)  Spring!
    }
}

✅ SÍ hacer:
class Order {
    private Money total;  // Solo dominio
    
    public void confirm() {
        // Lógica pura, cero dependencias
    }
}
```

**Regla 2: El caso de uso orquesta, no implementa**
```
✅ Correcto:
public class CreateOrderUseCase {
    // Inyecta puertos, no adaptadores
    private final OrderRepository repository;
    
    public void execute(CreateOrderInput input) {
        Order order = Order.create(input.getCustomerId());
        repository.save(order);  // Usa el puerto
    }
}

❌ Incorrecto:
public class CreateOrderUseCase {
    // Acoplado a la implementación
    private final JpaOrderRepositoryAdapter repository;
    
    public void execute(CreateOrderInput input) {
        // ...
    }
}
```

**Regla 3: Los adaptadores son intercambiables**
```
Hoy: FakePaymentProcessor
     ↓ (sin cambiar nada de dominio)
Mañana: StripePaymentProcessor
     ↓ (sin cambiar nada de dominio)
Pasado: PayPalPaymentProcessor
```

---

## 🧩 Mapa Conceptual

```
┌─────────────────────────────────────────────────────┐
│                  CLIENTE (REST)                     │
│         POST /api/orders + JSON                     │
└────────────────────┬────────────────────────────────┘
                     │
                     ↓
        ┌────────────────────────┐
        │  REST Controller        │  ← INPUT ADAPTER
        │  (OrderController)      │
        │ -  Recibe HTTP         │
        │ -  Valida formato      │
        │ -  Convierte a DTO     │
        └──────────┬─────────────┘
                   │
                   ↓
        ┌────────────────────────┐
        │  Application UseCase    │
        │  (CreateOrderUseCase)   │
        │ - Orquesta              │
        │ - Valida reglas app     │
        │ - Usa puertos           │
        └──────────┬─────────────┘
                   │
                   ↓
        ┌────────────────────────┐
        │  DOMAIN (Puro)          │
        │  (Order entity)         │
        │ - Order.create()        │
        │ - Lógica negocio        │
        │ - Sin dependencias      │
        └──────────┬─────────────┘
                   │
        ┌──────────┴────────────────────────┐
        ↓                                   ↓
  ┌──────────────┐             ┌──────────────────┐
  │ OrderRepository │           │ PaymentProcessor │
  │   (PUERTO)      │           │    (PUERTO)      │
  └────────┬────────┘           └────────┬─────────┘
           │                             │
           ↓                             ↓
  ┌──────────────────────┐  ┌──────────────────────┐
  │JpaOrderRepositoryAdapter│  │FakePaymentProcessor │
  │ (OUTPUT ADAPTER)       │  │ (OUTPUT ADAPTER)    │
  │ - Convierte a JPA      │  │ - Simula pagos      │
  │ - Persiste en BD       │  │ - Para testing      │
  └──────────┬─────────────┘  └─────────────────────┘
             │
             ↓
        ┌─────────────┐
        │  H2 Database │
        └─────────────┘
```

---

## 🔑 Value Objects vs Entidades

### Value Object (Money, OrderId)
- **Identidad**: No tiene, dos Money("10", "EUR") son iguales
- **Mutabilidad**: Inmutable
- **Comparación**: Por valor
- **Responsabilidades**: Validar, comparar, operaciones

```java
Money m1 = Money.of(new BigDecimal("10.00"), "EUR");
Money m2 = Money.of(new BigDecimal("10.00"), "EUR");
m1.equals(m2);  // true (son iguales por valor)
m1.isGreaterThan(m2);  // false
m1.add(m2);  // Money(20.00, EUR)
```

### Entidad (Order, OrderItem)
- **Identidad**: Tiene un ID único
- **Mutabilidad**: Mutable (a través de métodos)
- **Comparación**: Por identidad
- **Responsabilidades**: Contener lógica de negocio

```java
Order o1 = Order.create("customer-1");
Order o2 = Order.create("customer-1");
o1.equals(o2);  // false (IDs diferentes, aunque mismo customer)
o1.addItem(item);  // Modifica el estado
o1.confirm();  // Cambia estado: PENDING → CONFIRMED
```

---

## 📐 Flujo de Datos

### Entrada (Cliente → Dominio)
```
JSON
  ↓ (OrderController convierte)
DTO (AddItemRequest)
  ↓ (UseCase convierte)
DTO (AddItemToOrderInput)
  ↓ (UseCase invoca)
Order.addItem(OrderItem)
  ↓ (Dominio valida)
Excepción si error
```

### Salida (Dominio → Cliente)
```
Order
  ↓ (UseCase convierte)
DTO (AddItemToOrderOutput)
  ↓ (Controller convierte)
JSON
  ↓ (HTTP Response)
Cliente
```

---

## ⚠️ Errores Comunes

### ❌ Error 1: Usar JPA annotations en el dominio
```java
// MALO
class Order {
    @Entity
    @Table(name = "orders")
    @Column(name = "customer_id")
    private String customerId;
}
```
**Por qué falla**: Acoplamiento con Spring Data, difícil testear

**Solución**: 
- Dominio puro sin anotaciones
- Entidad JPA separada en adapter

### ❌ Error 2: Lógica en el adaptador
```java
// MALO
@PostMapping("/{orderId}/pay")
public void pay(@PathVariable String orderId) {
    Order order = repo.findById(orderId);
    if (order.getStatus().equals("CONFIRMED")) {  // ¡En el adaptador!
        order.setStatus("PAID");
    }
}
```
**Por qué falla**: Lógica duplicada, difícil de reutilizar

**Solución**:
- `order.pay()` en el dominio
- Adaptador solo valida que el dominio lo ejecutó

### ❌ Error 3: Inyectar adaptadores en casos de uso
```java
// MALO
public class CreateOrderUseCase {
    private final JpaOrderRepositoryAdapter adapter;  // ¡Acoplado!
}
```
**Por qué falla**: No puedes reemplazar Jpa con Mongo sin cambiar el caso de uso

**Solución**:
```java
public class CreateOrderUseCase {
    private final OrderRepository port;  // Interfaz, intercambiable
}
```

---

## ✅ Checklist: ¿Mi Arquitectura es Hexagonal?

### Dominio
- [ ] Sin import de Spring
- [ ] Sin import de JPA
- [ ] Sin import de HTTP
- [ ] Toda la lógica de negocio aquí
- [ ] Value Objects inmutables
- [ ] Entidades con métodos de transición

### Puertos
- [ ] Interfaces claras
- [ ] Métodos mínimos (no genéricos)
- [ ] DTOs para input/output
- [ ] Ubicados en Application layer

### Adaptadores
- [ ] Implementan exactamente un puerto
- [ ] Traducen entre dominio y tecnología
- [ ] Pueden cambiar sin afectar dominio
- [ ] Concentran todas las dependencias de framework

### Casos de Uso
- [ ] Orquestan el dominio
- [ ] Inyectan puertos, no adaptadores
- [ ] Input/Output DTOs
- [ ] Validan reglas de aplicación (no de negocio)

### Tests
- [ ] Tests de dominio sin mocks
- [ ] Tests de integridad sin BD real
- [ ] Tests con el framework real (Spring)

---

## 🎓 Analogía: Restaurante

```
Dominio = Cocinero
- Sabe hacer un plato bien
- No necesita saber cómo se toma el pedido
- No necesita saber cómo se entrega
- Solo ejecuta la receta

Puertos = Interfaz de comunicación
- "Dame ingredientes, devuelvo un plato"
- El cocinero no sabe quién pide

Adaptadores = Meseros y Repartidores
- Reciben pedido del cliente (HTTP)
- Lo convierten al formato del cocinero (DTO)
- El cocinero cocina (Dominio)
- Lo convierten al formato del cliente (JSON)
- Lo entregan

Casos de Uso = Chef Manager
- Coordina todo
- Decide si se puede cocinar algo
- Maneja excepciones
```

---

## 📖 Para Profundizar

**Lectura esencial**: Clean Architecture - Robert C. Martin (Capítulo 22)

**Concepto**: Dependency Rule
```
Los niveles internos no pueden depender de los externos.
El dominio no depende de nada.
Los adaptadores dependen del dominio.
```

---

## 🚀 Resumen en Línea

> "Una buena arquitectura es aquella donde puedes:
> 1. Cambiar de BD sin tocar una línea de negocio
> 2. Cambiar de REST a GraphQL sin tocar lógica
> 3. Escribir tests sin mocks complejos
> 4. Entender qué hace el sistema en 5 minutos"

**En este proyecto puedes hacer TODO eso. ¡Eso es arquitectura hexagonal! ✅**
