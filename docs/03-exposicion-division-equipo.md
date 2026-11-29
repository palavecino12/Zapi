# 3. División del backend para la exposición (3 integrantes)

La división sigue el recorrido natural del sistema: **cómo está armado** (1) → **qué hace el negocio** (2) → **qué información se obtiene y cómo se prueba** (3). Cada parte se puede estudiar por separado. Los bloques "Para conectar" indican qué decir al pasarle la palabra al siguiente integrante.

Material común para los tres: leer [A.3 Las capas](02-backend-java-documentacion-tecnica.md#a3-las-capas-y-cómo-se-relacionan) y [A.5 Recorrido de una petición](02-backend-java-documentacion-tecnica.md#a5-recorrido-de-una-petición-patch-apiproducts7790001stock) (10 minutos).

Para la demo, el backend puede levantarse **sin MySQL** con datos de ejemplo:

```bash
cd backend-java
mvnw.cmd spring-boot:test-run        # API en http://localhost:8080/api
```

Las credenciales de demo están en `src/test/java/com/zapi/backend/demo/DemoDataConfig.java`.

---

## Integrante 1 · Arquitectura, configuración, persistencia y seguridad

### Temas

1. Qué es Spring Boot y por qué se migró desde Express: inyección de dependencias, beans y anotaciones.
2. Estructura de carpetas y responsabilidad de cada capa (Controller → Service → Repository → Entity, más DTO).
3. Configuración: `application.properties`, perfiles (`dev`, `prod`, `create-admin`), variables de entorno y `.env`.
4. Conexión a MySQL: `DatabaseConfig` (URL de Prisma → JDBC), `ddl-auto=none` y estrategia de nombres.
5. Entidades y relaciones: `Product`, `Sale`, `SaleItem`, `Payment`, `User` y los enums.
6. DTOs con `record` y por qué no se devuelven entidades.
7. Autenticación: login, BCrypt, JWT (HS256, `sub`, `role`, `exp`).
8. Autorización: `JwtAuthenticationFilter` + `SecurityConfig` (rutas públicas / autenticadas / ADMIN), CORS, 401 vs 403.
9. Creación de administradores por terminal (`CreateAdminRunner`).

### Archivos que debe conocer

| Archivo | Qué explicar |
|---|---|
| `pom.xml` | Dependencias: web, JPA, validation, security, jjwt, mysql, h2 (test). |
| `BackendJavaApplication` | `@SpringBootApplication`, `main`, JVM en UTC y exclusión de `UserDetailsServiceAutoConfiguration`. |
| `shared/config/AppProperties` | `@ConfigurationProperties`: propiedades tipadas. |
| `shared/config/DatabaseConfig` | Conversión de `mysql://` a `jdbc:mysql://`. |
| `shared/config/SecurityConfig` | Reglas de acceso, CORS y `PasswordEncoder`. |
| `users/CreateAdminRunner` | `CommandLineRunner` con `@Profile`. |
| `products/Product`, `sales/Sale`, `sales/SaleItem`, `payments/Payment`, `users/User` | Anotaciones JPA y relaciones. |
| `shared/security/JwtService`, `JwtAuthenticationFilter`, `JsonSecurityHandlers`, `AuthenticatedUser` | Ciclo de vida del token. |
| `auth/AuthController`, `auth/AuthService`, `users/UserRepository`, `auth/dto/*` | Login y `/me`. |
| `resources/application*.properties`, `.env.example` | Variables y perfiles. |

### Ejemplos de código para mostrar

- Relación 1-N con su FK (`Sale` ↔ `SaleItem`):

```java
// Sale.java
@OneToMany(mappedBy = "sale", cascade = CascadeType.PERSIST)
private List<SaleItem> items = new ArrayList<>();

// SaleItem.java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "saleId", nullable = false)
private Sale sale;
```

- Reglas de acceso (`SecurityConfig`):

```java
.requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
.requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
.requestMatchers(HttpMethod.GET, "/api/products/all", "/api/products/inactive", "/api/products/code/*").hasRole("ADMIN")
.requestMatchers(HttpMethod.GET, "/api/products", "/api/products/*").permitAll()
.requestMatchers("/api/**").hasRole("ADMIN")
```

- Login (`AuthService.login`): buscar el usuario, verificar que esté activo, `passwordEncoder.matches` y `jwtService.generateToken`.

### Recorrido práctico (demo de 5 minutos)

1. Mostrar la estructura de carpetas en el IDE y `application.properties` con `${JWT_SECRET:}`: "ninguna clave está en el código".
2. Levantar el backend y mostrar en la consola el perfil activo y el puerto.
3. En Postman: `POST /api/auth/login` con credenciales incorrectas → 401 "Usuario o contraseña incorrectos".
4. Login correcto → copiar el `token` y pegarlo en [jwt.io](https://jwt.io) para mostrar `sub`, `role` y `exp` (es un token de demo, no de producción).
5. `GET /api/auth/me` sin token → 401. Con token → 200.
6. `GET /api/products/all` con el token del usuario EMPLOYEE → 403 "No tenés permisos...".

### Preguntas posibles y respuestas

| Pregunta | Respuesta |
|---|---|
| ¿Qué es un *bean*? | Un objeto que crea y administra Spring. Las clases con `@Service`, `@RestController`, `@Repository`, `@Component` o `@Configuration` se convierten en beans y se inyectan por constructor. |
| ¿Por qué inyección por constructor y no `new`? | Para desacoplar: la clase no decide qué implementación usa. Así se pueden reemplazar piezas en los tests (por ejemplo, el mock de Mercado Pago) y los campos pueden ser `final`. |
| ¿Por qué `ddl-auto=none`? | La estructura de la base la definen las migraciones de Prisma, que ya están en producción. Si Hibernate modificara las tablas, podría romper datos reales. |
| ¿Qué diferencia hay entre una entidad y un DTO? | La entidad representa una fila de la base y la administra JPA. El DTO define el contrato de la API. Separarlos evita exponer campos sensibles (`passwordHash`) y los ciclos de las relaciones. |
| ¿Cómo se guardan las contraseñas? | Como hash BCrypt con costo 12. BCrypt agrega una sal aleatoria y es lento a propósito, lo que dificulta los ataques de fuerza bruta. Nunca se guarda ni se devuelve la contraseña. |
| ¿Qué contiene el JWT y dónde se guarda? | `sub` (id del usuario), `role`, `iat` y `exp`, firmados con HS256 usando `JWT_SECRET`. El frontend lo guarda en `sessionStorage` y lo envía en el header `Authorization: Bearer`. |
| ¿Cuál es la diferencia entre 401 y 403? | 401: no sabemos quién sos (no hay token, o es inválido o está vencido). 403: sabemos quién sos, pero tu rol no tiene permiso. |
| ¿Por qué el login responde el mismo mensaje si el usuario no existe o si la contraseña es incorrecta? | Para no revelar qué nombres de usuario existen (enumeración de usuarios). |
| ¿Por qué se desactiva CSRF? | CSRF afecta a las aplicaciones que autentican con cookies. Esta API usa un token en el header, que el navegador no envía solo. |
| ¿Qué es CORS? | Una regla del navegador: una página solo puede llamar a otro dominio si ese servidor lo autoriza. Se permite `FRONTEND_URL`. |
| ¿Por qué la JVM está en UTC? | Prisma guarda las fechas en UTC. Con la JVM en UTC, Hibernate lee exactamente esos valores. La conversión a hora argentina se hace explícitamente donde hace falta. |
| ¿Por qué `JWT_SECRET` debe tener 32 caracteres o más? | HS256 usa una clave de 256 bits. Una clave más corta es más fácil de adivinar, y la librería JJWT la rechaza. |

**Para conectar:** "Ya vimos cómo está armado el backend y cómo se protege. Ahora [Integrante 2] va a mostrar qué hace el negocio: productos, stock y ventas con Mercado Pago."

---

## Integrante 2 · Productos, stock, ventas, checkout y Mercado Pago

### Temas

1. CRUD de productos y borrado lógico (ocultar/restaurar).
2. Repositorios: consultas derivadas (`findByCodeAndIsActiveTrue`) y `@Query` con `UPDATE`.
3. Validación de entrada con Bean Validation (equivalente a Zod).
4. Gestión de stock: sumar stock con un `UPDATE` atómico.
5. Revisión de stock físico en una sola transacción.
6. Checkout: venta PENDING, `priceAtSale` y total calculado en el servidor.
7. Integración con Mercado Pago: preferencia, `external_reference`, `back_urls`, `notification_url`.
8. Webhook: verificación del pago, idempotencia, transacción y protección contra la sobreventa.
9. Historial de ventas agrupado por día.

### Archivos que debe conocer

| Archivo | Qué explicar |
|---|---|
| `products/ProductController`, `stock/StockController` | Rutas, `@Valid` y `@ResponseStatus(CREATED)`. |
| `products/ProductService`, `stock/StockService` | Reglas de negocio y `@Transactional`. |
| `products/ProductRepository` | `incrementStock`, `decreaseStockIfAvailable`. |
| `products/dto/*`, `products/dto/ProductUpdateDTO` | Validaciones y mensajes. |
| `sales/SaleController`, `sales/SaleService` | Checkout e historial. |
| `sales/Sale`, `SaleItem`, `Payment`, `SaleStatus` | Modelo de venta. |
| `payments/mercadopago/*` | Cliente REST y DTOs. |
| `payments/PaymentController`, `payments/PaymentService` | Webhook. |

### Ejemplos de código para mostrar

- Protección contra la sobreventa (`ProductRepository`):

```java
@Query("UPDATE Product p SET p.stock = p.stock - :quantity WHERE p.id = :id AND p.stock >= :quantity")
int decreaseStockIfAvailable(@Param("id") Integer id, @Param("quantity") int quantity);
```

- Creación de la venta con sus items (`SaleService.createPendingSale`): `sale.addItem(new SaleItem(product, quantity, product.getPrice()))` y un solo `saleRepository.save(sale)` gracias a `cascade = PERSIST`.
- Confirmación del pago (`PaymentService.confirmSale`): monto, stock, PAID y `Payment` dentro de `transactionTemplate`.

### Recorrido práctico (demo de 6 minutos)

1. `GET /api/products` (público): solo productos activos con stock.
2. `POST /api/products` con precio 0 → 400 "El precio debe ser mayor a 0". Corregirlo → 201.
3. `PATCH /api/products/{code}` (ocultar) → desaparece de `GET /api/products`. `PATCH .../restore` → vuelve a aparecer.
4. `PATCH /api/products/{code}/stock` con `{ "quantity": 5 }` → el stock sube.
5. `POST /api/products/review-stock` con un producto que coincide, uno con faltante y uno con sobrante → mostrar `correct` / `missing` / `surplus`.
6. `POST /api/sales/checkout` pidiendo más unidades que el stock → 409 "Stock insuficiente para ...".
7. Mostrar el test `PaymentWebhookTest` (Mercado Pago simulado) y explicar el flujo del webhook. Con un token de PRUEBA y un túnel (ngrok) se puede mostrar el flujo real en *sandbox* (ver [04-pruebas.md](04-pruebas.md#46-mercado-pago-pruebas-reales-con-credenciales-de-prueba)).
8. `GET /api/sales/history` → ventas pagadas agrupadas por día.

### Preguntas posibles y respuestas

| Pregunta | Respuesta |
|---|---|
| ¿Por qué ocultar en lugar de borrar? | Los productos vendidos están referenciados por `SaleItem` (clave foránea). Borrarlos rompería el historial. Ocultar (`isActive = false`) los saca del catálogo sin perder datos. |
| ¿Por qué el stock se descuenta en el webhook y no en el checkout? | Porque en el checkout el cliente todavía no pagó. Si abandona el pago, el stock no debe bajar. Recién cuando Mercado Pago confirma el pago se descuenta. |
| ¿Qué pasa si dos personas compran el último producto al mismo tiempo? | Las dos pueden iniciar el checkout, pero al confirmar, el `UPDATE ... WHERE stock >= cantidad` solo afecta una fila para la primera. La segunda obtiene 0 filas, se hace rollback y la venta queda PENDING. Nunca queda stock negativo. |
| ¿Qué es `priceAtSale`? | El precio del producto en el momento de la compra. Si después se cambia el precio, el historial y las estadísticas siguen mostrando lo que realmente se cobró. |
| ¿Por qué el total se calcula en el servidor? | Para no confiar en el cliente: alguien podría modificar el precio desde el navegador. El backend usa los precios de la base. |
| ¿Cómo se relaciona el pago de Mercado Pago con nuestra venta? | Con `external_reference`: al crear la preferencia se envía el id de la `Sale`, y Mercado Pago lo devuelve en el pago. |
| ¿Qué pasa si Mercado Pago envía el mismo webhook dos veces? | Se verifica si ya existe un `Payment` con ese `providerPaymentId`. Además, la columna es UNIQUE: si dos notificaciones llegan a la vez, el segundo INSERT falla y se ignora. El stock se descuenta una sola vez. |
| ¿Por qué no se confía en el body del webhook? | Cualquiera podría enviar un POST falso. Por eso solo se usa el id para **consultar** el pago a Mercado Pago con nuestro token, y se verifica el estado y el monto reales. |
| ¿Por qué el webhook siempre responde 200? | Si respondiera un error, Mercado Pago reintentaría la notificación muchas veces. Los errores se registran en el log. |
| ¿Qué es una transacción y dónde se usa? | Un conjunto de operaciones que se ejecutan todas o ninguna. Se usa en la revisión de stock, en la creación de la venta y en la confirmación del pago (stock + PAID + Payment). |
| ¿Por qué `RestClient` y no el SDK de Mercado Pago? | Para no agregar una dependencia, para ver exactamente qué se envía y para poder simularlo en los tests con `@MockitoBean`. |

**Para conectar:** "Todas estas ventas quedan registradas. [Integrante 3] va a mostrar cómo las convertimos en estadísticas, cómo se conectan con el frontend y cómo probamos todo."

---

## Integrante 3 · Estadísticas, integración con el frontend, errores y pruebas

### Temas

1. Cómo se definieron los endpoints a partir de los componentes del frontend.
2. Los 9 endpoints de `/api/statistics` y el enum `StatisticsPeriod`.
3. Zona horaria: por qué se agrupa en hora de Argentina (`BusinessTime`) y el rango [desde, hasta).
4. Dos estrategias de cálculo: agregación en la base (JPQL `GROUP BY`) o en Java.
5. Manejo centralizado de errores (`GlobalExceptionHandler`) y formato `{ "message" }`.
6. Integración con el frontend: `statisticsService.ts`, `useStatistics`, `useDateAnalysis` y `VITE_API_URL`.
7. Pruebas automatizadas: JUnit 5, MockMvc, H2, Mockito y reloj fijo.
8. Pruebas manuales con Postman y modo demo.
9. Módulo de IA: botón **Consultar a la IA**, una sola llamada a Gemini que reutiliza `StatisticsService`, prompt con reglas y manejo de errores.

### Archivos que debe conocer

| Archivo | Qué explicar |
|---|---|
| `statistics/StatisticsController` | Parámetros `period`, `limit`, `from`/`to` (`@DateTimeFormat`), `month`/`year`. |
| `statistics/StatisticsService` | `rangeFor`, `getRevenue`, `getWeekdayAverage`, `getBestDays`, `dailyTotals`. |
| `shared/time/BusinessTime`, `shared/config/TimeConfig` | Conversión de zonas horarias y `Clock`. |
| `sales/SaleItemRepository`, `SaleRepository` | JPQL con `SELECT new`, `SUM` y `GROUP BY`. |
| `statistics/dto/*` | Respuestas. |
| `shared/exception/*` | Manejo de errores. |
| `frontend/src/features/statistics/services/statisticsService.ts` | Llamadas a la API. |
| `frontend/src/features/statistics/hooks/*` | Estados de carga y error, `Promise.all`, `AbortController`. |
| `frontend/src/features/statistics/pages/Statistics.tsx` | Conexión de cada componente con su dato. |
| `ai/AiInsightsService`, `ai/GeminiClient`, `resources/prompts/statistics-insights.md` | Datos que se mandan a Gemini, la llamada con el SDK oficial y las reglas del prompt. |
| `frontend/src/features/ai/*` | Servicio, hook `useAiInsights` (solo al tocar el botón, descarta respuestas viejas) y `AiInsightsCard`. |
| `src/test/java/...` | Tests y modo demo (`TestBackendJavaApplication`, `DemoDataConfig`). |

### Ejemplos de código para mostrar

- Agregación en la base (`SaleItemRepository.findRevenueByCategory`):

```java
SELECT new com.zapi.backend.statistics.dto.CategoryRevenueDTO(p.category, SUM(i.quantity * i.priceAtSale))
FROM SaleItem i JOIN i.sale s JOIN i.product p
WHERE s.status = :status AND s.createdAt >= :from AND s.createdAt < :to
GROUP BY p.category ORDER BY SUM(i.quantity * i.priceAtSale) DESC
```

- Período y zona horaria: `rangeFor(period)` y `businessTime.startOfDayUtc(...)` (ver [C.7](02-backend-java-documentacion-tecnica.md#c7-estadísticas-rango-de-fechas-y-zona-horaria)).
- Hook del frontend: `Promise.all` con las 6 peticiones del tablero y `controller.abort()` cuando cambia el período.
- Un test con reloj fijo:

```java
@Test
void evolucionDeIngresosSemanalUsaLaZonaHorariaDeArgentina() throws Exception {
    mockMvc.perform(get("/api/statistics/revenue?period=week").header("Authorization", adminToken()))
           .andExpect(jsonPath("$.data[5].date").value("19 Nov"))
           .andExpect(jsonPath("$.data[5].revenue").value(2700)); // guardada el 20/11 02:00 UTC
}
```

### Recorrido práctico (demo de 6 minutos)

1. Levantar el modo demo (`mvnw.cmd spring-boot:test-run`) y el frontend con `VITE_API_URL=http://localhost:8080/api`.
2. Entrar a **Estadísticas** y cambiar el filtro (Hoy / 7 días / Mes / Año): mostrar cómo cambian las tarjetas y los gráficos.
3. En "Este mes" aparece el **Análisis por fecha**: cambiar el mes y el rango.
4. Abrir DevTools → Network y mostrar las peticiones a `/api/statistics/...` con el header `Authorization`.
5. En Postman: `GET /api/statistics/summary?period=decade` → 400 con un mensaje claro. Sin token → 401.
6. Ejecutar `mvnw.cmd test` y mostrar los 92 tests en verde.
7. Tocar **Consultar a la IA**: sin `GEMINI_API_KEY` muestra el error con **Reintentar**; con la key, el resumen y los consejos. Cambiar el filtro y mostrar que la respuesta anterior desaparece.

### Preguntas posibles y respuestas

| Pregunta | Respuesta |
|---|---|
| ¿Cómo decidieron qué endpoints crear? | Cada componente de estadísticas tenía comentado qué endpoint necesitaba y qué estructura esperaba. Se respetó esa estructura, y donde el frontend no definía algo (umbral de stock bajo, días sin ventas) se tomó una decisión documentada. |
| ¿Por qué solo cuentan las ventas PAID? | Una venta PENDING puede no pagarse nunca. Los ingresos reales son los confirmados por Mercado Pago. El gráfico de estados sí muestra todas. |
| ¿Qué problema hay con las fechas? | La base guarda UTC (3 horas más que Argentina). Una venta de las 22:30 del día 20 queda guardada el 21 a la 01:30. Por eso se convierte a la hora argentina antes de agrupar y los rangos se calculan desde las 00:00 de Argentina. |
| ¿Por qué algunos cálculos se hacen en la base y otros en Java? | Sumas y rankings (`GROUP BY`) son más eficientes en la base. Agrupar por día argentino requiere convertir las zonas horarias, algo que en MySQL depende de tablas que no siempre están instaladas. Se resolvió en Java, que lo hace igual en cualquier base. |
| ¿Qué es "últimos 7 días"? | Hoy más los 6 días anteriores, calculados en hora argentina. "Este mes" va del día 1 a hoy y "Este año" del 1 de enero a hoy. |
| ¿Cómo se calcula el promedio por día de la semana? | Se suman los ingresos de todos los lunes (o martes, etc.) del mes y se dividen por la cantidad de ese día de la semana que hubo, contando como 0 los días sin ventas. En el mes actual solo se cuentan los días hasta hoy. |
| ¿Cómo se manejan los errores? | Los services lanzan `ApiException` con su status. `GlobalExceptionHandler` convierte cualquier excepción en `{ "message": "..." }`. El frontend lee siempre `errorResponse.message`. |
| ¿Qué pasa en el frontend si cambio el período rápido? | El hook cancela las peticiones anteriores con `AbortController`, así nunca se muestran datos de un período viejo. |
| ¿Cómo prueban sin afectar la base real ni hacer pagos? | Los tests usan H2 en memoria (se crea y se borra en cada ejecución), un reloj fijo y un mock de Mercado Pago. Se verifica qué se le enviaría a Mercado Pago sin llamarlo. |
| ¿Qué diferencia hay entre un test unitario y uno de integración? | El unitario prueba una clase aislada (`JwtServiceTest`). El de integración levanta la aplicación completa y hace peticiones HTTP con MockMvc, pasando por seguridad, validaciones, servicios y base (`StatisticsControllerTest`). |
| ¿Gemini puede inventar números? | El prompt le prohíbe usar datos que no recibió y las cifras las calcula el backend con las mismas consultas que la pantalla. Igual se muestra un aviso de que el texto lo generó una IA. |
| ¿Qué datos se le mandan a Gemini? | Solo totales del período y nombres de productos con su stock y unidades vendidas. Nunca usuarios, contraseñas, pagos ni datos de clientes. La API key está solo en el backend. |
| ¿Qué pasa si Gemini falla o no hay key? | El backend responde con un mensaje claro: 503 sin key, 429 si se alcanzó el límite de uso, 504 si tardó demasiado y 502 si la respuesta vino vacía. El frontend lo muestra con un botón **Reintentar**. |
| ¿Cómo apunta el frontend al backend Java? | Con la variable `VITE_API_URL=http://localhost:8080/api`. Todos los services del frontend construyen las URLs a partir de ella. |

**Cierre:** resumir que el backend Java reemplaza al de Node con los mismos contratos, suma las estadísticas reales y está cubierto por 92 tests automatizados.
