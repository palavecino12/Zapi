# 2. Documentación técnica del backend Java

Guía para entender el backend de Zapi. Está escrita para alguien que sabe Java básico (clases, objetos, interfaces, listas) y todavía no conoce Spring Boot.

---

# A. Arquitectura general

## A.1 Tecnologías

| Tecnología | Para qué se usa | Equivalente en Node |
|---|---|---|
| **Java 21** | Lenguaje. Se usan `record` para los DTO y `switch` con flechas. | TypeScript |
| **Spring Boot 4** | Framework: arma la aplicación, el servidor web y la inyección de dependencias. | Express |
| **Spring Web MVC** | Controllers REST (`@RestController`, `@GetMapping`...). | `Router` de Express |
| **Spring Data JPA + Hibernate** | Acceso a la base mediante entidades y repositorios. | Prisma |
| **MySQL Connector/J** | Driver de MySQL. | Driver interno de Prisma |
| **Bean Validation** (`@NotBlank`, `@Positive`...) | Validar los datos de entrada. | Zod |
| **Spring Security** | Cadena de filtros, reglas de acceso por rol y BCrypt. | `authMiddleware` + `adminMiddleware` + bcryptjs |
| **JJWT** | Crear y validar los JWT. | jsonwebtoken |
| **RestClient** (Spring) | Llamar a la API de Mercado Pago. | SDK `mercadopago` |
| **JUnit 5 + MockMvc + Mockito + H2** | Tests automatizados. | — |

## A.2 Organización de carpetas

```
backend-java/
├── pom.xml                          Dependencias y build (Maven)
├── .env.example                     Variables de entorno de ejemplo
└── src/
    ├── main/java/com/zapi/backend/
    │   ├── BackendJavaApplication   Punto de entrada (main) + zona horaria UTC
    │   ├── shared/                  Lo que usan varios módulos
    │   │   ├── config/              AppProperties, SecurityConfig (rutas y roles, CORS, BCrypt),
    │   │   │                        DatabaseConfig (DATABASE_URL Prisma o JDBC), TimeConfig (Clock)
    │   │   ├── security/            JwtService, JwtAuthenticationFilter, respuestas 401/403
    │   │   ├── exception/           ApiException + GlobalExceptionHandler
    │   │   ├── dto/                 MessageResponse
    │   │   └── time/                BusinessTime (fechas en hora de Argentina)
    │   ├── auth/                    AuthController, AuthService, dto/
    │   ├── users/                   User, Role, UserRepository, CreateAdminRunner
    │   ├── products/                ProductController, ProductService, ProductRepository, Product, dto/
    │   ├── stock/                   StockController, StockService, dto/
    │   ├── sales/                   SaleController, SaleService, Sale, SaleItem, SaleStatus, repositorios, dto/
    │   ├── payments/                PaymentController, PaymentService, Payment, PaymentRepository,
    │   │                            mercadopago/ (cliente HTTP y DTOs de Mercado Pago)
    │   ├── statistics/              StatisticsController, StatisticsService, dto/
    │   └── ai/                      AiController, AiInsightsService, GeminiClient, AiProperties, dto/
    ├── main/resources/
    │   ├── application.properties          Configuración común (lee variables de entorno)
    │   ├── application-dev.properties      Perfil desarrollo (muestra SQL)
    │   ├── application-prod.properties     Perfil producción
    │   ├── application-create-admin.properties  Perfil para crear administradores
    │   └── prompts/statistics-insights.md      Instrucciones (en español) para Gemini
    └── test/                        Tests + modo demo (H2 con datos de ejemplo)
```

**Organización por módulo (dominio).** Cada carpeta agrupa todo lo de una funcionalidad: su controller,
su service, su repositorio, sus entidades y sus DTOs. Así, para entender o cambiar "ventas" se mira solo
`sales/`. Las capas (controller → service → repository) siguen existiendo dentro de cada módulo, y lo
transversal (seguridad, configuración, errores, fechas) vive en `shared/`. Los módulos se usan entre sí
a través de sus services y repositorios públicos (por ejemplo, `ai` usa `StatisticsService`).

## A.3 Las capas y cómo se relacionan

```
             HTTP (JSON)
                 │
   ┌─────────────▼──────────────┐
   │ Filtros de Spring Security │  JwtAuthenticationFilter + reglas de SecurityConfig
   └─────────────┬──────────────┘
                 │ (si tiene permiso)
   ┌─────────────▼──────────────┐
   │        Controller          │  Lee la ruta, query params y el body (DTO), valida con @Valid
   └─────────────┬──────────────┘
                 │ llama a
   ┌─────────────▼──────────────┐
   │          Service           │  Reglas de negocio, transacciones, cálculos
   └──────┬──────────────┬──────┘
          │              │
┌─────────▼────────┐  ┌──▼──────────────────────┐
│    Repository    │  │ MercadoPagoClient (HTTP) │
└─────────┬────────┘  └─────────────────────────┘
          │ Hibernate (JPA) genera el SQL
   ┌──────▼──────┐
   │    MySQL    │
   └─────────────┘
```

| Capa | Responsabilidad | Qué NO hace |
|---|---|---|
| **Controller** | Definir la URL y el método HTTP, recibir DTOs, validarlos (`@Valid`) y devolver la respuesta con el código correcto. | No contiene reglas de negocio ni accede a la base. |
| **Service** | Aplicar las reglas (por ejemplo "no se puede sumar stock a un producto oculto"), coordinar repositorios, abrir transacciones y convertir entidades en DTOs. | No conoce HTTP: no maneja requests ni status. |
| **Repository** | Consultar y guardar entidades. | No decide nada: solo lee y escribe datos. |
| **Entity** | Representar una fila de una tabla (`@Entity`, `@Table`, `@Column`). | No se devuelve directamente al cliente. |
| **DTO** | Definir **exactamente** qué entra y qué sale de la API. | No tiene lógica, son `record` de Java. |
| **Exception** | Convertir cualquier error en `{ "message": "..." }` con el status correcto. | — |

**¿Por qué DTOs y no devolver la entidad?** Para no exponer datos internos (por ejemplo el `passwordHash` de `User`), evitar los ciclos de las relaciones (`Sale` → `SaleItem` → `Sale`...) y poder cambiar la base sin romper el contrato con el frontend.

## A.4 Inyección de dependencias

Spring crea **una instancia** de cada clase anotada con `@Service`, `@RestController`, `@Repository`, `@Component` o `@Configuration` (son los *beans*) y se la pasa por constructor a quien la necesite:

```java
@Service
public class StockService {
    private final ProductRepository productRepository;

    // Spring ve que el constructor necesita un ProductRepository y le pasa el que ya creó.
    public StockService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
}
```

Nunca escribimos `new StockService(...)`. Esto se llama **inversión de control**: el framework arma el grafo de objetos. Gracias a eso, en los tests se puede reemplazar una pieza por un *mock* (por ejemplo `MercadoPagoClient`).

## A.5 Recorrido de una petición: `PATCH /api/products/7790001/stock`

1. **Tomcat** (el servidor embebido de Spring Boot) recibe el HTTP.
2. **CORS** verifica que el origen (`http://localhost:5173`) esté permitido.
3. **`JwtAuthenticationFilter`** lee `Authorization: Bearer <token>` y lo valida con `JwtService`. Si es válido, guarda `AuthenticatedUser(id, role)` en el `SecurityContext`.
4. **Reglas de `SecurityConfig`**: `/api/**` requiere `ROLE_ADMIN`. Sin token, `JsonSecurityHandlers.Unauthorized` responde 401. Con rol EMPLOYEE, `Forbidden` responde 403.
5. **`DispatcherServlet`** busca el método que atiende la ruta: `StockController.addStock`.
6. Jackson convierte el body `{ "quantity": 5 }` en `AddStockRequest`. `@Valid` verifica `@Positive`. Si falla, se lanza `MethodArgumentNotValidException`, que termina en 400.
7. **`StockService.addStock`** (dentro de una transacción) busca el producto, valida las reglas y ejecuta `UPDATE Product SET stock = stock + 5`.
8. El service devuelve un `ProductResponse` (DTO). El controller lo envuelve en `ProductOperationResponse("Stock actualizado correctamente", product)`.
9. Jackson convierte el record en JSON y se responde **200**.
10. Si en cualquier paso se lanza una excepción, **`GlobalExceptionHandler`** la transforma en `{ "message": "..." }` con el status que corresponda.

## A.6 Conexión con MySQL

- `application.properties` lee `DATABASE_URL`, `DB_USERNAME` y `DB_PASSWORD`.
- `DatabaseConfig` crea el `DataSource` (pool de conexiones HikariCP). Si la URL tiene el formato de Prisma (`mysql://usuario:clave@host:3306/base`), la convierte a `jdbc:mysql://host:3306/base` y separa usuario y contraseña.
- Hibernate traduce las entidades a SQL. Hay tres propiedades importantes:
  - `ddl-auto=none`: **nunca** modifica las tablas, porque las administran las migraciones de Prisma.
  - `PhysicalNamingStrategyStandardImpl`: usa los nombres tal cual (`createdAt`, `isActive`) en lugar de convertirlos a `created_at`.
  - `hibernate.jdbc.time_zone=UTC` junto con la JVM en UTC: las fechas se leen y escriben en UTC, igual que Prisma.
- Las fechas por defecto (`@default(now())` en Prisma) se completan en Java con `@PrePersist`, porque Hibernate envía todas las columnas en el INSERT.

## A.7 Autenticación y autorización

**Login** (`POST /api/auth/login`):

1. `AuthService.login` busca el usuario por `username`, ya recortado con `trim`.
2. Si no existe, está inactivo o la contraseña no coincide (`passwordEncoder.matches`, BCrypt), responde 401 con **el mismo mensaje** en los tres casos para no revelar qué usuarios existen.
3. `JwtService.generateToken` firma un JWT HS256 con `sub` = id, `role` y `exp` = ahora + `JWT_EXPIRES_IN`.
4. Responde `{ token, user: { id, username, role } }`. El frontend lo guarda en `sessionStorage`.

**Peticiones siguientes:** el frontend envía `Authorization: Bearer <token>` (lo hace `authFetch`). El filtro lo valida y Spring Security aplica las reglas:

| Regla (SecurityConfig) | Rutas |
|---|---|
| `permitAll()` | `POST /api/auth/login`, `GET /api/products` y `/api/products/{code}`, `POST /api/sales/checkout`, `POST /api/payments/webhook` |
| `authenticated()` | `GET /api/auth/me` (ADMIN o EMPLOYEE) |
| `hasRole("ADMIN")` | Todo lo demás bajo `/api/**` |

El token es **compatible** con el de Node: un token emitido por un backend sirve en el otro si comparten `JWT_SECRET`.

## A.8 Manejo de errores

- Los services lanzan `ApiException` con status y mensaje, usando las fábricas `notFound`, `conflict`, `badRequest` y `unauthorized`.
- `GlobalExceptionHandler` (`@RestControllerAdvice`) captura todo y responde `{ "message": "..." }`:

| Excepción | Status |
|---|---|
| `ApiException` | El que trae (400/401/404/409) |
| `MethodArgumentNotValidException` (falla `@Valid`) | 400 con el primer mensaje |
| `HttpMessageNotReadableException` (JSON inválido) | 400 |
| `MissingServletRequestParameterException` / `MethodArgumentTypeMismatchException` | 400 |
| `NoResourceFoundException` | 404 |
| `HttpRequestMethodNotSupportedException` | 405 |
| `DataIntegrityViolationException` (UNIQUE/FK) | 409 |
| `MercadoPagoException` | 502 |
| Cualquier otra | 500 "Error interno del servidor" (se registra en el log) |

- Los 401 y 403 de seguridad ocurren **antes** del controller, por eso los responde `JsonSecurityHandlers` con el mismo formato.

---

# B. Funcionalidades por módulo

## B.1 Productos

| Archivo | Responsabilidad |
|---|---|
| `products/ProductController` | Rutas `/api/products` (listar, buscar, crear, editar, ocultar, restaurar, borrar). |
| `products/ProductService` | Reglas: el cliente solo ve productos activos con stock, el código no puede repetirse y ocultar es un borrado lógico. |
| `products/ProductRepository` | Consultas derivadas (`findByCodeAndIsActiveTrue`...) y `UPDATE` de stock. |
| `products/Product` | Tabla `Product`. |
| `products/dto/*`, `products/dto/ProductUpdateDTO` | Entradas (`CreateProductRequest`, `ProductUpdateDTO`) y salidas (`ProductResponse`, `ProductOperationResponse`). |

Reglas: **ocultar** (`PATCH /{code}`) pone `isActive = false`. El producto desaparece para el cliente pero conserva su historial de ventas. **Restaurar** lo vuelve a activar. Borrar definitivamente (`DELETE /{id}`) solo se permite si el producto nunca se vendió.

## B.2 Stock

| Archivo | Responsabilidad |
|---|---|
| `stock/StockController` | `PATCH /api/products/{code}/stock` y `POST /api/products/review-stock`. |
| `stock/StockService` | Sumar stock (solo a productos activos) y revisar el stock físico. |
| `products/ProductRepository.incrementStock` | `UPDATE ... SET stock = stock + :quantity` atómico. |

**Revisión de stock físico:** el administrador cuenta la mercadería y envía `{ code, physicalStock }` por producto. Para cada uno se calcula `difference = |físico − sistema|` y el estado: `correct` (coincide), `missing` (falta) o `surplus` (sobra). Después se reemplaza el stock por el físico. Todo ocurre en **una transacción**, así que si un código no existe no se modifica ningún producto.

## B.3 Ventas y checkout

| Archivo | Responsabilidad |
|---|---|
| `sales/SaleController` | `POST /api/sales/checkout`, `GET /api/sales/history`, `GET /api/sales/statistics`. |
| `sales/SaleService` | Crear la venta PENDING y la preferencia de Mercado Pago. Armar el historial. |
| `sales/Sale`, `sales/SaleItem`, `sales/SaleStatus` | Venta, items y estados. |
| `sales/SaleRepository` | Consultas con `JOIN FETCH` (historial y estadísticas). |

Flujo del checkout:

```
Frontend (carrito) ──POST /api/sales/checkout { cart }──► SaleService.createCheckout
   1. Busca los productos activos por id (404 si falta alguno)
   2. Valida el stock (409 "Stock insuficiente para X.")
   3. Calcula el total con los precios de la BASE (no se confía en el cliente)
   4. Guarda Sale(PENDING) + SaleItems(priceAtSale) en una transacción
   5. Crea la preferencia en Mercado Pago con external_reference = sale.id
◄── { "url": init_point } ── el frontend redirige al cliente a Mercado Pago
```

El stock **no** se descuenta en el checkout. Se descuenta en el webhook, cuando el pago está confirmado.

## B.4 Mercado Pago y webhooks

| Archivo | Responsabilidad |
|---|---|
| `payments/mercadopago/MercadoPagoClient` | `POST /checkout/preferences` y `GET /v1/payments/{id}` con `Authorization: Bearer MP_ACCESS_TOKEN`. |
| `payments/mercadopago/MercadoPagoDtos` | Records con los campos de Mercado Pago (`init_point`, `external_reference`, `transaction_amount`...). |
| `payments/PaymentController` | `POST /api/payments/webhook`: extrae `data.id` y **siempre** responde 200. |
| `payments/PaymentService` | Confirma el pago. |
| `payments/Payment`, `payments/PaymentRepository` | Registro del pago confirmado. |

Flujo del webhook (`PaymentService.processPayment`):

```
Mercado Pago ──POST /api/payments/webhook { type: "payment", data: { id } }──►
  1. GET /v1/payments/{id} a Mercado Pago: se obtiene el estado REAL (no se confía en el body)
  2. ¿status == "approved"? Si no, termina
  3. ¿ya existe Payment con ese providerPaymentId? Si existe, termina (idempotencia)
  4. Busca la Sale por external_reference. Si ya está PAID, termina
  5. ¿transaction_amount == sale.total? Si no coincide, error (se registra en el log)
  6. TRANSACCIÓN:
       - descuenta el stock de cada item (UPDATE ... WHERE stock >= cantidad; si alguno da 0 filas, rollback)
       - sale.status = PAID
       - INSERT Payment (providerPaymentId UNIQUE: si dos webhooks llegan juntos, el segundo falla y se ignora)
◄── 200 OK (siempre)
```

## B.5 Historial

`GET /api/sales/history` devuelve las ventas **PAID con pago registrado**, agrupadas por la fecha del pago en hora de Argentina y ordenadas de la más reciente a la más antigua:

```json
{ "history": [ { "date": "2026-11-20", "totalSales": 2, "totalAmount": 3300,
                 "sales": [ { "id": 1, "total": 1500, "status": "PAID", "createdAt": "...Z",
                              "items": [ { "quantity": 1, "priceAtSale": 1500, "product": { "name": "Coca Cola" } } ],
                              "payment": { "paymentMethod": "account_money", "createdAt": "...Z" } } ] } ] }
```

## B.6 Estadísticas

| Archivo | Responsabilidad |
|---|---|
| `statistics/StatisticsController` | 9 endpoints `GET /api/statistics/...`. |
| `statistics/StatisticsService` | Rangos de fechas, agrupaciones y promedios. |
| `shared/time/BusinessTime` | Conversión UTC ↔ Argentina y "hoy". |
| `sales/SaleItemRepository` | Agregaciones con JPQL: `SUM`, `GROUP BY` y top productos. |
| `sales/SaleRepository` | Ventas por rango y conteo por estado. |
| `products/ProductRepository` | Conteos de stock. |
| `statistics/dto/*` | Respuestas y el enum `StatisticsPeriod`. |

Hay dos estrategias de cálculo, y conviene saber explicar las dos:

1. **En la base (JPQL con `GROUP BY`)**: top productos, ingresos por categoría, ventas por estado y stock. La base hace la suma y Java recibe pocas filas.
2. **En Java**: ingresos por día, resumen, promedios por día de la semana y mejores días. Se traen las ventas del rango y se agrupan en Java porque **el día depende de la zona horaria de Argentina**, y hacerlo en MySQL requiere tablas de zonas horarias que no siempre están instaladas.

El detalle de cada endpoint está en [01-inventario-y-migracion.md](01-inventario-y-migracion.md#13-endpoints-nuevos-de-estadísticas).

## B.7 Autenticación

| Archivo | Responsabilidad |
|---|---|
| `auth/AuthController` | `POST /api/auth/login`, `GET /api/auth/me`. |
| `auth/AuthService` | Verificar credenciales y emitir el token. Consultar el usuario de la sesión. |
| `shared/security/JwtService` | Firmar y validar JWT (HS256). Interpretar `JWT_EXPIRES_IN`. |
| `shared/security/JwtAuthenticationFilter` | Leer el header `Authorization` en cada petición. |
| `shared/security/JsonSecurityHandlers` | Respuestas 401/403 en JSON. |
| `shared/security/AuthenticatedUser` | Datos del usuario autenticado (`id`, `role`). |
| `shared/config/SecurityConfig` | Reglas por ruta y rol, CORS y `PasswordEncoder` (BCrypt costo 12). |

## B.8 Usuarios

No hay endpoints para gestionar usuarios (tampoco los había en Node). Los administradores se crean por terminal con `CreateAdminRunner` (perfil `create-admin`), que valida que la contraseña tenga al menos 8 caracteres y que el usuario no exista, y guarda el hash BCrypt. Los hashes generados por `bcryptjs` (Node) y por `BCryptPasswordEncoder` (Java) son compatibles entre sí.

## B.9 IA: consejos sobre las estadísticas (Gemini)

| Archivo | Responsabilidad |
|---|---|
| `ai/AiController` | `POST /api/ai/statistics-insights?period=week` (solo ADMIN, misma regla `/api/**` que estadísticas). |
| `ai/AiInsightsService` | Arma el JSON del período **reutilizando `StatisticsService`** y llama a Gemini. |
| `ai/GeminiClient` | Única llamada al SDK oficial `com.google.genai:google-genai` y traducción de errores. |
| `ai/AiProperties` | `GEMINI_API_KEY`, `GEMINI_MODEL` (por defecto `gemini-3.5-flash-lite`) y timeout. |
| `resources/prompts/statistics-insights.md` | Instrucciones en español: rol, formato y reglas (no inventar datos). |
| `statistics/StatisticsService` | Suma dos métodos internos, sin endpoint propio: `getPeriodDates` y `getRestockCandidates`. |

**Flujo.** El frontend manda solo el período. El backend calcula resumen, ingresos por fecha, top productos,
ingresos por categoría, ventas por estado, inventario y **productos para reponer** (activos con stock menor
o igual a `LOW_STOCK_THRESHOLD`, con las unidades vendidas en el período), los convierte a JSON y hace
**una sola** llamada a la Interactions API:

```java
CreateModelInteraction params = CreateModelInteraction.builder()
        .model(properties.modelOrDefault())          // gemini-3.5-flash-lite
        .input(InteractionsInput.of(input))          // período con fechas + JSON
        .systemInstruction(systemInstruction)        // prompts/statistics-insights.md
        .store(false)                                // Google no guarda la interacción
        .build();

client.interactions.create()
        .body(CreateInteractionRequestBody.of(params))
        .timeout(Duration.ofSeconds(30))
        .retryConfig(RetryConfig.noRetries())        // un 429 se informa enseguida
        .call();
```

Sin herramientas, sin historial y sin base de datos nueva. A Gemini **no** se le mandan usuarios,
contraseñas, pagos ni datos de clientes: solo totales y nombres de productos.

**Errores** (siempre `{ "message": "..." }`):

| Situación | HTTP |
|---|---|
| Falta `GEMINI_API_KEY` (la app arranca igual) | 503 |
| Límite de uso de Gemini (429) | 429 |
| Gemini no respondió a tiempo | 504 |
| Respuesta vacía | 502 |
| Key o modelo inválidos (400/401/403/404 de Gemini) | 502 |
| Otro error de Gemini o de red | 502 |

**Por qué el stock necesitó un método nuevo.** `GET /api/statistics/stock` devuelve solo *cuántos*
productos hay en cada situación, no *cuáles*. Para poder aconsejar "qué reponer primero" se agregó
`getRestockCandidates` en `StatisticsService` (uso interno), sin cambiar el endpoint existente.

---

# C. Explicación de código

## C.1 Entidad JPA: `Product`

```java
@Entity
@Table(name = "Product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // AUTO_INCREMENT de MySQL
    private Integer id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false, precision = 10, scale = 2) // DECIMAL(10,2): BigDecimal, nunca double
    private BigDecimal price;

    @Column(nullable = false)
    private Boolean isActive = true;                       // borrado lógico

    @PrePersist                                            // se ejecuta antes del INSERT
    void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now(ZoneOffset.UTC);
    }
}
```

- **Recibe/devuelve:** nada. Es el "molde" de una fila.
- **Por qué `BigDecimal`:** `double` tiene errores de redondeo (0.1 + 0.2 ≠ 0.3), y con dinero no se puede usar.
- **Relaciones** (en `Sale`/`SaleItem`/`Payment`): `@ManyToOne` + `@JoinColumn(name = "saleId")` indica qué columna es la FK. `@OneToMany(mappedBy = "sale")` es el lado inverso. `fetch = LAZY` hace que la relación se cargue solo cuando se usa.

## C.2 Repositorio: consultas derivadas, JPQL y `UPDATE`

```java
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Spring genera: SELECT * FROM Product WHERE code = ? AND isActive = true
    Optional<Product> findByCodeAndIsActiveTrue(String code);

    // UPDATE atómico: la base suma, así no se pisa con otra operación simultánea
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Product p SET p.stock = p.stock + :quantity WHERE p.code = :code")
    int incrementStock(@Param("code") String code, @Param("quantity") int quantity);

    // Solo descuenta si alcanza. Devuelve 0 si no había stock suficiente
    @Modifying(flushAutomatically = true)
    @Query("UPDATE Product p SET p.stock = p.stock - :quantity WHERE p.id = :id AND p.stock >= :quantity")
    int decreaseStockIfAvailable(@Param("id") Integer id, @Param("quantity") int quantity);
}
```

- `JpaRepository<Product, Integer>` ya trae `findAll`, `findById`, `save`, `delete` y `count`.
- `Optional<Product>` obliga a contemplar el caso "no existe" (`orElseThrow`).
- La condición `stock >= :quantity` dentro del `UPDATE` es la protección contra la sobreventa: la verificación y la resta ocurren en la misma sentencia.

Agregación con DTO (`SaleItemRepository`):

```java
@Query("""
        SELECT new com.zapi.backend.statistics.dto.TopProductDTO(p.name, SUM(i.quantity))
        FROM SaleItem i JOIN i.sale s JOIN i.product p
        WHERE s.status = :status AND s.createdAt >= :from AND s.createdAt < :to
        GROUP BY p.id, p.name
        ORDER BY SUM(i.quantity) DESC, p.name ASC
        """)
List<TopProductDTO> findTopProducts(SaleStatus status, LocalDateTime from, LocalDateTime to, Pageable pageable);
```

`SELECT new ...` construye directamente el DTO con el resultado del `GROUP BY`. El `Pageable` (`PageRequest.of(0, 5)`) agrega el `LIMIT 5`.

## C.3 Service con transacción: `StockService.reviewStock`

```java
@Service
@Transactional                                   // todos los métodos públicos corren en una transacción
public class StockService {
    public ReviewStockResponse reviewStock(ReviewStockRequest request) {
        // 1. Sin códigos repetidos
        Set<String> codes = new HashSet<>();
        for (var item : request.products())
            if (!codes.add(item.code())) throw ApiException.badRequest("No puedes enviar productos repetidos.");

        // 2. Todos deben existir y estar activos
        List<Product> databaseProducts = productRepository.findByCodeInAndIsActiveTrue(codes);
        if (databaseProducts.size() != request.products().size())
            throw ApiException.notFound("Uno o más productos no existen o están inactivos.");

        // 3. Comparar y actualizar
        for (var item : request.products()) {
            Product product = productsByCode.get(item.code());
            int difference = Math.abs(item.physicalStock() - product.getStock());
            String status = item.physicalStock() == product.getStock() ? "correct"
                          : item.physicalStock() < product.getStock() ? "missing" : "surplus";
            results.add(new ReviewStockResponse.Result(..., difference, status));
            product.setStock(item.physicalStock());  // no hace falta save(): "dirty checking"
        }
        return new ReviewStockResponse("Revisión de stock completada.", results);
    }
}
```

- **Recibe:** el DTO ya validado. **Devuelve:** el resultado por producto.
- **`@Transactional`:** si se lanza una excepción, se hace *rollback* y no queda ningún stock a medio actualizar.
- **Dirty checking:** las entidades leídas dentro de una transacción están "administradas". Al confirmar la transacción, Hibernate detecta qué cambió y hace los `UPDATE` solo.

## C.4 Transacción programática: `PaymentService.processPayment`

```java
public void processPayment(String paymentId) {
    var payment = mercadoPagoClient.getPayment(paymentId);         // fuera de la transacción (HTTP)
    if (!"approved".equals(payment.status())) return;
    if (paymentRepository.existsByProviderPaymentId(String.valueOf(payment.id()))) return;

    try {
        transactionTemplate.executeWithoutResult(status -> confirmSale(saleId, payment, providerPaymentId));
    } catch (DataIntegrityViolationException ex) {
        // otro webhook simultáneo ya insertó el mismo providerPaymentId: se ignora
    }
}
```

- **Por qué `TransactionTemplate` y no `@Transactional`:** la llamada HTTP a Mercado Pago queda **fuera** de la transacción, para no mantener conexiones de la base abiertas mientras se espera a la red. Además, una anotación `@Transactional` en un método privado llamado desde la misma clase no se aplicaría, porque Spring solo intercepta las llamadas que vienen desde afuera del bean.
- `confirmSale` descuenta el stock, marca PAID y crea el `Payment`. Si `decreaseStockIfAvailable` devuelve 0, se lanza un 409 y el rollback deshace **todo**, incluido el stock que ya se había descontado de otros productos. El test `sinStockAlConfirmarSeDeshaceTodaLaTransaccion` lo verifica.

## C.5 Controller y validación

```java
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)                       // 201
    public ProductOperationResponse createProduct(@Valid @RequestBody CreateProductRequest request) {
        ProductResponse product = productService.createProduct(request.product());
        return new ProductOperationResponse("Producto creado con éxito", product);
    }
}
```

```java
public record CreateProductRequest(
        @NotNull(message = "Los datos del producto son obligatorios") @Valid ProductData product) {

    public record ProductData(
            @NotBlank(message = "El código es obligatorio") String code,
            @NotNull @Positive(message = "El precio debe ser mayor a 0") BigDecimal price,
            @NotNull @PositiveOrZero(message = "El stock no puede ser negativo") Integer stock, ...) { }
}
```

- `@RequestBody`: Jackson convierte el JSON en el record.
- `@Valid`: ejecuta las validaciones, también en el objeto anidado gracias al `@Valid` de `product`.
- Si una validación falla, el método **no se ejecuta** y `GlobalExceptionHandler` responde 400 con el mensaje.

## C.6 Seguridad: el filtro JWT

```java
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            try {
                AuthenticatedUser user = jwtService.validateToken(authorization.substring(7));
                var auth = new UsernamePasswordAuthenticationToken(user, null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + user.role().name())));
                SecurityContextHolder.getContext().setAuthentication(auth);   // "req.user = ..."
            } catch (JwtService.InvalidTokenException ex) {
                request.setAttribute(AUTH_ERROR_ATTRIBUTE, ex.getMessage());  // motivo para el 401
            }
        }
        chain.doFilter(request, response);   // siempre continúa: SecurityConfig decide si deja pasar
    }
}
```

El filtro solo **identifica** al usuario. Quien **autoriza** es `SecurityConfig`. Por eso un token inválido no bloquea las rutas públicas (igual que en Node, donde las rutas públicas no usaban `authMiddleware`).

## C.7 Estadísticas: rango de fechas y zona horaria

```java
DateRange rangeFor(StatisticsPeriod period) {
    LocalDate today = businessTime.today();                 // hoy en Argentina
    LocalDate tomorrow = today.plusDays(1);
    return switch (period) {
        case DAY   -> new DateRange(today, tomorrow);
        case WEEK  -> new DateRange(today.minusDays(6), tomorrow);
        case MONTH -> new DateRange(today.withDayOfMonth(1), tomorrow);
        case YEAR  -> new DateRange(today.withDayOfYear(1), tomorrow);
    };
}

// BusinessTime
public LocalDateTime startOfDayUtc(LocalDate businessDate) {      // 20/11 00:00 AR -> 20/11 03:00 UTC
    return businessDate.atStartOfDay(zone).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
}
public LocalDate toBusinessDate(LocalDateTime utcDateTime) {      // 21/11 01:30 UTC -> 20/11 AR
    return utcDateTime.atOffset(ZoneOffset.UTC).atZoneSameInstant(zone).toLocalDate();
}
```

- Los rangos son **[desde, hasta)**: incluyen el primer día y excluyen el último. Así no hay problemas con las 23:59:59.999.
- `Clock` se inyecta (ver `TimeConfig`): en los tests se usa un reloj fijo y "hoy" siempre es el 20/11/2026.

## C.8 Mercado Pago con `RestClient`

```java
this.restClient = RestClient.builder()
        .baseUrl("https://api.mercadopago.com")
        .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
        .build();

public MercadoPagoDtos.PreferenceResponse createPreference(MercadoPagoDtos.PreferenceRequest request) {
    return restClient.post().uri("/checkout/preferences").body(request).retrieve()
            .body(MercadoPagoDtos.PreferenceResponse.class);
}
```

`@JsonProperty("init_point")` en los records traduce entre el *snake_case* de Mercado Pago y el *camelCase* de Java. Los errores de red o de autenticación se convierten en `MercadoPagoException`, que el handler devuelve como 502.

## C.9 Configuración tipada: `AppProperties`

```java
@ConfigurationProperties(prefix = "zapi")
public record AppProperties(String frontendUrl, String backendUrl, String timezone,
                            Cors cors, Jwt jwt, MercadoPago mercadoPago, Statistics statistics) { ... }
```

```properties
zapi.jwt.secret=${JWT_SECRET:}          # toma la variable de entorno JWT_SECRET
zapi.jwt.expires-in=${JWT_EXPIRES_IN:8h} # con valor por defecto 8h
```

`${VARIABLE:defecto}` toma el valor de la variable de entorno y, si no existe, usa el que está después de los dos puntos. Así, ninguna credencial queda escrita en el código.
