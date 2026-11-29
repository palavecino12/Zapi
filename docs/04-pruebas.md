# 4. Pruebas del backend Java

Este documento tiene dos partes: las **pruebas automatizadas** (JUnit) que ya están en el repositorio y una guía de **pruebas manuales** (64 casos) para ejecutar con Postman, Insomnia o Thunder Client.

> **Colección lista para importar:** [`postman/zapi-backend-java.postman_collection.json`](postman/zapi-backend-java.postman_collection.json). Incluye todos los casos de este documento, con validación del código HTTP y variables que se completan solas (token e id del producto de prueba). Postman e Insomnia la importan directamente, y Thunder Client también (*Collections → Import*).

---

## 4.1 Pruebas automatizadas

```bash
cd backend-java
mvnw.cmd test            # Windows
./mvnw test              # Linux / macOS
```

- Usan una base **H2 en memoria** con modo de compatibilidad MySQL (`src/test/resources/application-test.properties`), así que **no** tocan la base real.
- Mercado Pago está **simulado** con `@MockitoBean`: no se hace ninguna llamada real ni ningún pago.
- Gemini también está **simulado** (`GeminiClient` con `@MockitoBean`) y el perfil de test deja `zapi.ai.api-key` vacía: los tests nunca consultan a la IA real, aunque la máquina tenga `GEMINI_API_KEY`.
- El reloj está fijo en el **viernes 20/11/2026 12:00 (Argentina)**, por lo que los resultados de las estadísticas son siempre los mismos.

| Clase | Tipo | Tests | Qué cubre |
|---|---|---|---|
| `BackendJavaApplicationTests` | Integración | 1 | El contexto de Spring arranca con toda la configuración. |
| `auth/AuthControllerTest` | Integración (MockMvc) | 9 | Login correcto/incorrecto/inactivo, validación, `/me` con y sin token, token inválido, 403 para EMPLOYEE. |
| `products/ProductControllerTest` | Integración (MockMvc) | 21 | Lista pública, búsqueda, alta/duplicado/validaciones/JSON inválido, edición, ocultar/restaurar, borrado, stock, revisión de stock (diferencias, repetidos, inexistentes, rollback). |
| `sales/SaleControllerTest` | Integración (MockMvc) | 10 | Checkout (venta PENDING, total, datos enviados a Mercado Pago), stock insuficiente, producto inexistente u oculto, carrito vacío, fallo de Mercado Pago (502), historial por día de Argentina y estadísticas heredadas. |
| `payments/PaymentWebhookTest` | Integración (MockMvc) | 8 | Pago aprobado, idempotencia, pago no aprobado, monto distinto, rollback por falta de stock, notificaciones ignoradas y error de Mercado Pago. |
| `statistics/StatisticsControllerTest` | Integración (MockMvc) | 18 | Los 9 endpoints de estadísticas con datos controlados, el borde de zona horaria, las validaciones y los permisos. |
| `shared/security/JwtServiceTest` | Unitario | 6 | Generación/validación, vencimiento, firma con otra clave, clave corta o vacía, formato de `JWT_EXPIRES_IN`. |
| `shared/config/DatabaseConfigTest` | Unitario | 2 | Conversión de la URL de Prisma a JDBC. |
| `statistics/dto/StatisticsPeriodTest` | Unitario | 3 | Conversión y validación del parámetro `period`. |
| `ai/AiControllerTest` | Integración (MockMvc) | 8 | Permisos iguales a estadísticas, solo POST, período inválido sin llamar a la IA, fechas de cada filtro, cifras calculadas en el back, orden de productos para reponer, ausencia de datos personales, período sin ventas y error 429. |
| `ai/GeminiClientTest` | Unitario | 6 | Falta de `GEMINI_API_KEY` (503), respuesta vacía (502), límite de uso (429), timeout (504), key o modelo inválidos y otros errores (502). |
| **Total** | | **92** | |

Los reportes quedan en `backend-java/target/surefire-reports/`.

---

## 4.2 Preparar el entorno para las pruebas manuales

### Opción A: modo demo, sin MySQL (recomendada para practicar)

```bash
cd backend-java
mvnw.cmd spring-boot:test-run
```

- La API queda en `http://localhost:8080/api` con una base H2 en memoria y **datos de demo**: 13 productos (uno oculto, dos agotados y dos con stock bajo) y ventas de todo el año en los 4 estados.
- Crea un usuario **ADMIN** y un usuario **EMPLOYEE**. Sus credenciales de demo están en `src/test/java/com/zapi/backend/demo/DemoDataConfig.java`.
- Sin `MP_ACCESS_TOKEN`, el checkout responde 502 (caso T38). Para probar el checkout real, definir la variable de entorno con un token de **prueba** antes de levantarlo.

### Opción B: con MySQL

1. Base creada con las migraciones de Prisma (`cd backend && npx prisma migrate deploy`).
2. `backend-java/.env` completado a partir de `.env.example`.
3. Crear un administrador:
   ```bash
   mvnw.cmd -DskipTests package
   java -jar target/backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=create-admin
   ```
4. Para las pruebas de permisos (T04, T08, T61) hace falta un usuario **EMPLOYEE**. Se puede crear con el mismo comando y luego cambiarle el rol en MySQL: ``UPDATE `User` SET role = 'EMPLOYEE' WHERE username = '...';``.
5. Cargar los datos de prueba: [`datos-de-prueba.sql`](datos-de-prueba.sql). Usa fechas relativas a hoy, así que las estadísticas de "hoy", "7 días", "mes" y "año" siempre tienen datos.
6. Levantar el backend: `mvnw.cmd spring-boot:run`.

### Datos necesarios para cada grupo de pruebas

| Grupo | Datos necesarios |
|---|---|
| Autenticación | Un usuario ADMIN activo (y uno EMPLOYEE para los 403). |
| Productos cliente | Al menos un producto activo con stock. Usar su código en `{{productCode}}`. |
| Productos admin / Stock | Ninguno: las pruebas crean el producto `{{testCode}}` (`TEST-0001`). Si ya existe, cambiar la variable. |
| Checkout | El producto de prueba (T12) y `MP_ACCESS_TOKEN` de **prueba**. |
| Historial / Estadísticas | Ventas PAID con su `Payment` en distintos días, y algunas PENDING, CANCELLED y EXPIRED (las trae el modo demo o `datos-de-prueba.sql`). |
| T63 | Un producto que ya tenga ventas, con su id en `{{productId}}`. |

### Variables de la colección

| Variable | Valor |
|---|---|
| `baseUrl` | `http://localhost:8080/api` |
| `adminUser` / `adminPassword` | Credenciales del ADMIN (completarlas; **no** subirlas al repositorio). |
| `employeeUser` / `employeePassword` | Credenciales del EMPLOYEE. |
| `token` / `employeeToken` | Se completan solas con T01 y T04. |
| `productCode` / `productId` | Un producto existente con stock y ventas. |
| `testCode` | Código del producto que crean las pruebas (`TEST-0001`). |
| `testProductId` | Se completa solo con T12. |

Ejecutarlas **en orden**: T01 guarda el token y T12 crea el producto que usan las pruebas siguientes.

---

## 4.3 Resumen de casos

| ID | Prueba | Método | Ruta (después de `/api`) | HTTP |
|---|---|---|---|---|
| T01 | Login correcto (ADMIN) | `POST` | `/auth/login` | 200 |
| T02 | Login con contraseña incorrecta | `POST` | `/auth/login` | 401 |
| T03 | Login sin usuario (validación) | `POST` | `/auth/login` | 400 |
| T04 | Login de EMPLOYEE (para pruebas de permisos) | `POST` | `/auth/login` | 200 |
| T05 | Obtener usuario autenticado | `GET` | `/auth/me` | 200 |
| T06 | Usuario autenticado sin token | `GET` | `/auth/me` | 401 |
| T07 | Usuario autenticado con token inválido | `GET` | `/auth/me` | 401 |
| T08 | Ruta de ADMIN con token de EMPLOYEE | `GET` | `/products/all` | 403 |
| T09 | Listar productos del cliente | `GET` | `/products` | 200 |
| T10 | Obtener producto por código | `GET` | `/products/{{productCode}}` | 200 |
| T11 | Producto inexistente | `GET` | `/products/0000000000000` | 404 |
| T12 | Crear producto | `POST` | `/products` | 201 |
| T13 | Crear producto con código repetido | `POST` | `/products` | 409 |
| T14 | Crear producto con precio inválido | `POST` | `/products` | 400 |
| T15 | Crear producto con stock negativo | `POST` | `/products` | 400 |
| T16 | Crear producto sin token | `POST` | `/products` | 401 |
| T17 | Crear producto con JSON mal formado | `POST` | `/products` | 400 |
| T18 | Listar todos los productos | `GET` | `/products/all` | 200 |
| T19 | Listar productos ocultos | `GET` | `/products/inactive` | 200 |
| T20 | Buscar por código (activo o inactivo) | `GET` | `/products/code/{{testCode}}` | 200 |
| T21 | Modificar producto | `PUT` | `/products/{{testCode}}` | 200 |
| T22 | Modificar producto inexistente | `PUT` | `/products/NO-EXISTE` | 404 |
| T23 | Ocultar producto | `PATCH` | `/products/{{testCode}}` | 200 |
| T24 | Producto oculto no es visible para el cliente | `GET` | `/products/{{testCode}}` | 404 |
| T25 | Ocultar un producto ya oculto | `PATCH` | `/products/{{testCode}}` | 404 |
| T26 | Restaurar producto | `PATCH` | `/products/{{testCode}}/restore` | 200 |
| T27 | Restaurar un producto ya activo | `PATCH` | `/products/{{testCode}}/restore` | 404 |
| T28 | Actualizar (sumar) stock | `PATCH` | `/products/{{testCode}}/stock` | 200 |
| T29 | Sumar stock con cantidad 0 | `PATCH` | `/products/{{testCode}}/stock` | 400 |
| T30 | Sumar stock a producto inexistente | `PATCH` | `/products/NO-EXISTE/stock` | 404 |
| T31 | Revisar stock físico | `POST` | `/products/review-stock` | 200 |
| T32 | Revisar stock con códigos repetidos | `POST` | `/products/review-stock` | 400 |
| T33 | Revisar stock con un producto inexistente | `POST` | `/products/review-stock` | 404 |
| T34 | Checkout correcto | `POST` | `/sales/checkout` | 200 |
| T35 | Checkout con stock insuficiente | `POST` | `/sales/checkout` | 409 |
| T36 | Checkout con producto inexistente | `POST` | `/sales/checkout` | 404 |
| T37 | Checkout con carrito vacío | `POST` | `/sales/checkout` | 400 |
| T38 | Checkout sin Mercado Pago configurado | `POST` | `/sales/checkout` | 502 |
| T39 | Historial de ventas | `GET` | `/sales/history` | 200 |
| T40 | Historial sin token | `GET` | `/sales/history` | 401 |
| T41 | Estadísticas generales (heredadas de Node) | `GET` | `/sales/statistics` | 200 |
| T42 | Webhook sin id de pago | `POST` | `/payments/webhook` | 200 |
| T43 | Webhook de otro tipo | `POST` | `/payments/webhook` | 200 |
| T44 | Webhook con un pago inexistente | `POST` | `/payments/webhook` | 200 |
| T45 | Resumen de la semana | `GET` | `/statistics/summary?period=week` | 200 |
| T46 | Resumen del día / mes / año | `GET` | `/statistics/summary?period=month` | 200 |
| T47 | Evolución de ingresos (semana) | `GET` | `/statistics/revenue?period=week` | 200 |
| T48 | Evolución de ingresos (año) | `GET` | `/statistics/revenue?period=year` | 200 |
| T49 | Productos más vendidos | `GET` | `/statistics/top-products?period=month&limit=5` | 200 |
| T50 | Ventas por estado | `GET` | `/statistics/sale-status?period=month` | 200 |
| T51 | Estado del inventario | `GET` | `/statistics/stock` | 200 |
| T52 | Ingresos por categoría | `GET` | `/statistics/categories?period=year` | 200 |
| T53 | Ventas por rango de fechas | `GET` | `/statistics/by-date?from=2026-11-01&to=2026-11-28` | 200 |
| T54 | Promedio por día de la semana | `GET` | `/statistics/weekday-average?month=11&year=2026` | 200 |
| T55 | Mejores días del mes | `GET` | `/statistics/best-day?month=11&year=2026` | 200 |
| T56 | Período inválido | `GET` | `/statistics/summary?period=decade` | 400 |
| T57 | Rango de fechas invertido | `GET` | `/statistics/by-date?from=2026-11-20&to=2026-11-01` | 400 |
| T58 | Mes inválido | `GET` | `/statistics/weekday-average?month=13&year=2026` | 400 |
| T59 | Parámetro obligatorio faltante | `GET` | `/statistics/by-date?from=2026-11-01` | 400 |
| T60 | Estadísticas sin token | `GET` | `/statistics/stock` | 401 |
| T61 | Estadísticas con EMPLOYEE | `GET` | `/statistics/stock` | 403 |
| T62 | Ruta inexistente | `GET` | `/no-existe` | 404 |
| T63 | Eliminar producto con ventas | `DELETE` | `/products/{{productId}}` | 409 |
| T64 | Eliminar el producto de prueba | `DELETE` | `/products/{{testProductId}}` | 200 |
| T65 | IA sin token | `POST` | `/ai/statistics-insights?period=week` | 401 |
| T66 | IA con EMPLOYEE | `POST` | `/ai/statistics-insights?period=week` | 403 |
| T67 | IA con período inválido | `POST` | `/ai/statistics-insights?period=decade` | 400 |
| T68 | Consultar a la IA (ADMIN) | `POST` | `/ai/statistics-insights?period=week` | 200 con key / 503 sin key |

---

## 4.4 Casos de prueba detallados

### Autenticación

#### T01 · Login correcto (ADMIN)

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/auth/login`
- **Headers:** `Content-Type: application/json`
- **Body:**

  ```json
  {
    "username": "{{adminUser}}",
    "password": "{{adminPassword}}"
  }
  ```
- **Respuesta esperada:** `{ "token": "eyJ...", "user": { "id": 1, "username": "...", "role": "ADMIN" } }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Credenciales válidas generan un JWT y devuelven solo datos públicos (sin passwordHash). Postman guarda el token en {{token}}.

#### T02 · Login con contraseña incorrecta

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/auth/login`
- **Headers:** `Content-Type: application/json`
- **Body:**

  ```json
  {
    "username": "{{adminUser}}",
    "password": "incorrecta"
  }
  ```
- **Respuesta esperada:** `{ "message": "Usuario o contraseña incorrectos" }`
- **Código HTTP esperado:** **401**
- **Qué verifica:** No se revela si falló el usuario o la contraseña.

#### T03 · Login sin usuario (validación)

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/auth/login`
- **Headers:** `Content-Type: application/json`
- **Body:**

  ```json
  {
    "username": "   ",
    "password": "x"
  }
  ```
- **Respuesta esperada:** `{ "message": "El usuario es obligatorio" }`
- **Código HTTP esperado:** **400**
- **Qué verifica:** Validación de entrada (equivalente a Zod).

#### T04 · Login de EMPLOYEE (para pruebas de permisos)

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/auth/login`
- **Headers:** `Content-Type: application/json`
- **Body:**

  ```json
  {
    "username": "{{employeeUser}}",
    "password": "{{employeePassword}}"
  }
  ```
- **Respuesta esperada:** `{ "token": "...", "user": { "role": "EMPLOYEE", ... } }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Un empleado puede iniciar sesión. Postman guarda el token en {{employeeToken}}. (Requiere un usuario EMPLOYEE: existe en el modo demo.)

#### T05 · Obtener usuario autenticado

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/auth/me`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** `{ "user": { "id": 1, "username": "...", "role": "ADMIN" } }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** El token es válido y el usuario sigue activo.

#### T06 · Usuario autenticado sin token

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/auth/me`
- **Headers:** Ninguno
- **Body:** —
- **Respuesta esperada:** `{ "message": "No autorizado" }`
- **Código HTTP esperado:** **401**
- **Qué verifica:** Ruta protegida sin header Authorization.

#### T07 · Usuario autenticado con token inválido

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/auth/me`
- **Headers:** `Authorization: Bearer token.invalido.123`
- **Body:** —
- **Respuesta esperada:** `{ "message": "Token inválido o expirado" }`
- **Código HTTP esperado:** **401**
- **Qué verifica:** Firma o formato del JWT inválido.

#### T08 · Ruta de ADMIN con token de EMPLOYEE

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/products/all`
- **Headers:** `Authorization: Bearer {{employeeToken}}`
- **Body:** —
- **Respuesta esperada:** `{ "message": "No tenés permisos para realizar esta operación" }`
- **Código HTTP esperado:** **403**
- **Qué verifica:** Autorización por rol (403 ≠ 401).

### Productos (cliente, públicos)

#### T09 · Listar productos del cliente

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/products`
- **Headers:** Ninguno
- **Body:** —
- **Respuesta esperada:** `[ { "id": 1, "code": "...", "name": "...", "price": 1800.00, "stock": 40, "createdAt": "2026-...Z", "category": "...", "isActive": true } ]`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Solo productos activos con stock ≥ 1; no requiere token. createdAt en UTC (termina en Z).

#### T10 · Obtener producto por código

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/products/{{productCode}}`
- **Headers:** Ninguno
- **Body:** —
- **Respuesta esperada:** `{ "code": "{{productCode}}", "name": "...", "isActive": true, ... }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Búsqueda del escáner del cliente.

#### T11 · Producto inexistente

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/products/0000000000000`
- **Headers:** Ninguno
- **Body:** —
- **Respuesta esperada:** `{ "message": "Este producto no pertenece al negocio." }`
- **Código HTTP esperado:** **404**
- **Qué verifica:** Caso de dato inexistente.

### Productos (administrador)

#### T12 · Crear producto

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/products`
- **Headers:** `Content-Type: application/json`, `Authorization: Bearer {{token}}`
- **Body:**

  ```json
  {
    "product": {
      "code": "{{testCode}}",
      "name": "Producto de prueba",
      "price": 1500,
      "stock": 10,
      "category": "Golosinas"
    }
  }
  ```
- **Respuesta esperada:** `{ "message": "Producto creado con éxito", "product": { "id": 13, "code": "{{testCode}}", "isActive": true, ... } }`
- **Código HTTP esperado:** **201**
- **Qué verifica:** Alta de producto; Postman guarda el id en {{testProductId}}.

#### T13 · Crear producto con código repetido

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/products`
- **Headers:** `Content-Type: application/json`, `Authorization: Bearer {{token}}`
- **Body:**

  ```json
  {
    "product": {
      "code": "{{testCode}}",
      "name": "Duplicado",
      "price": 100,
      "stock": 1,
      "category": "Golosinas"
    }
  }
  ```
- **Respuesta esperada:** `{ "message": "El producto ya existe" }`
- **Código HTTP esperado:** **409**
- **Qué verifica:** El código es único (aunque el producto esté oculto).

#### T14 · Crear producto con precio inválido

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/products`
- **Headers:** `Content-Type: application/json`, `Authorization: Bearer {{token}}`
- **Body:**

  ```json
  {
    "product": {
      "code": "OTRO-1",
      "name": "X",
      "price": 0,
      "stock": 1,
      "category": "Golosinas"
    }
  }
  ```
- **Respuesta esperada:** `{ "message": "El precio debe ser mayor a 0" }`
- **Código HTTP esperado:** **400**
- **Qué verifica:** Validación de precio.

#### T15 · Crear producto con stock negativo

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/products`
- **Headers:** `Content-Type: application/json`, `Authorization: Bearer {{token}}`
- **Body:**

  ```json
  {
    "product": {
      "code": "OTRO-2",
      "name": "X",
      "price": 10,
      "stock": -1,
      "category": "Golosinas"
    }
  }
  ```
- **Respuesta esperada:** `{ "message": "El stock no puede ser negativo" }`
- **Código HTTP esperado:** **400**
- **Qué verifica:** Validación de stock.

#### T16 · Crear producto sin token

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/products`
- **Headers:** `Content-Type: application/json`
- **Body:**

  ```json
  {
    "product": {
      "code": "OTRO-3",
      "name": "X",
      "price": 10,
      "stock": 1,
      "category": "Golosinas"
    }
  }
  ```
- **Respuesta esperada:** `{ "message": "No autorizado" }`
- **Código HTTP esperado:** **401**
- **Qué verifica:** Ruta protegida.

#### T17 · Crear producto con JSON mal formado

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/products`
- **Headers:** `Content-Type: application/json`, `Authorization: Bearer {{token}}`
- **Body:**

  ```json
  { "product": 
  ```
- **Respuesta esperada:** `{ "message": "El cuerpo de la petición es inválido o tiene datos con formato incorrecto" }`
- **Código HTTP esperado:** **400**
- **Qué verifica:** Errores de formato no terminan en 500.

#### T18 · Listar todos los productos

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/products/all`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** Array con productos activos e inactivos
- **Código HTTP esperado:** **200**
- **Qué verifica:** Listado completo del administrador.

#### T19 · Listar productos ocultos

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/products/inactive`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** Array solo con isActive = false
- **Código HTTP esperado:** **200**
- **Qué verifica:** Filtro de inactivos.

#### T20 · Buscar por código (activo o inactivo)

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/products/code/{{testCode}}`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** `{ "code": "{{testCode}}", ... }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Endpoint conservado del prototipo Java (solo ADMIN).

#### T21 · Modificar producto

- **Método:** `PUT`
- **Endpoint:** `http://localhost:8080/api/products/{{testCode}}`
- **Headers:** `Content-Type: application/json`, `Authorization: Bearer {{token}}`
- **Body:**

  ```json
  {
    "name": "Producto de prueba editado",
    "price": 1750.50
  }
  ```
- **Respuesta esperada:** `{ "message": "Producto editado con éxito", "product": { "name": "Producto de prueba editado", "price": 1750.50, ... } }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Solo se editan nombre y precio.

#### T22 · Modificar producto inexistente

- **Método:** `PUT`
- **Endpoint:** `http://localhost:8080/api/products/NO-EXISTE`
- **Headers:** `Content-Type: application/json`, `Authorization: Bearer {{token}}`
- **Body:**

  ```json
  {
    "name": "X",
    "price": 10
  }
  ```
- **Respuesta esperada:** `{ "message": "El producto no existe." }`
- **Código HTTP esperado:** **404**
- **Qué verifica:** Caso de dato inexistente.

#### T23 · Ocultar producto

- **Método:** `PATCH`
- **Endpoint:** `http://localhost:8080/api/products/{{testCode}}`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** `{ "message": "Producto ocultado correctamente", "product": { "isActive": false, ... } }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Borrado lógico.

#### T24 · Producto oculto no es visible para el cliente

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/products/{{testCode}}`
- **Headers:** Ninguno
- **Body:** —
- **Respuesta esperada:** `{ "message": "Este producto no pertenece al negocio." }`
- **Código HTTP esperado:** **404**
- **Qué verifica:** El cliente no ve productos ocultos.

#### T25 · Ocultar un producto ya oculto

- **Método:** `PATCH`
- **Endpoint:** `http://localhost:8080/api/products/{{testCode}}`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** `{ "message": "El producto no existe" }`
- **Código HTTP esperado:** **404**
- **Qué verifica:** Solo se ocultan productos activos.

#### T26 · Restaurar producto

- **Método:** `PATCH`
- **Endpoint:** `http://localhost:8080/api/products/{{testCode}}/restore`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** `{ "message": "Producto recuperado correctamente", "product": { "isActive": true, ... } }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Reactivación.

#### T27 · Restaurar un producto ya activo

- **Método:** `PATCH`
- **Endpoint:** `http://localhost:8080/api/products/{{testCode}}/restore`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** `{ "message": "El producto no existe o ya está activo." }`
- **Código HTTP esperado:** **404**
- **Qué verifica:** Solo se restauran productos ocultos.

### Stock

#### T28 · Actualizar (sumar) stock

- **Método:** `PATCH`
- **Endpoint:** `http://localhost:8080/api/products/{{testCode}}/stock`
- **Headers:** `Content-Type: application/json`, `Authorization: Bearer {{token}}`
- **Body:**

  ```json
  {
    "quantity": 5
  }
  ```
- **Respuesta esperada:** `{ "message": "Stock actualizado correctamente", "product": { "stock": 15, ... } }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Suma atómica: el stock anterior (10) + 5.

#### T29 · Sumar stock con cantidad 0

- **Método:** `PATCH`
- **Endpoint:** `http://localhost:8080/api/products/{{testCode}}/stock`
- **Headers:** `Content-Type: application/json`, `Authorization: Bearer {{token}}`
- **Body:**

  ```json
  {
    "quantity": 0
  }
  ```
- **Respuesta esperada:** `{ "message": "La cantidad debe ser mayor a 0" }`
- **Código HTTP esperado:** **400**
- **Qué verifica:** Validación.

#### T30 · Sumar stock a producto inexistente

- **Método:** `PATCH`
- **Endpoint:** `http://localhost:8080/api/products/NO-EXISTE/stock`
- **Headers:** `Content-Type: application/json`, `Authorization: Bearer {{token}}`
- **Body:**

  ```json
  {
    "quantity": 3
  }
  ```
- **Respuesta esperada:** `{ "message": "El producto no existe." }`
- **Código HTTP esperado:** **404**
- **Qué verifica:** Caso de dato inexistente.

#### T31 · Revisar stock físico

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/products/review-stock`
- **Headers:** `Content-Type: application/json`, `Authorization: Bearer {{token}}`
- **Body:**

  ```json
  {
    "products": [
      { "code": "{{testCode}}", "physicalStock": 12 }
    ]
  }
  ```
- **Respuesta esperada:** `{ "message": "Revisión de stock completada.", "results": [ { "product": { "code": "{{testCode}}", "name": "..." }, "databaseStock": 15, "physicalStock": 12, "difference": 3, "status": "missing" } ] }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Comparación con el stock del sistema y reemplazo por el físico (correct / missing / surplus).

#### T32 · Revisar stock con códigos repetidos

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/products/review-stock`
- **Headers:** `Content-Type: application/json`, `Authorization: Bearer {{token}}`
- **Body:**

  ```json
  {
    "products": [
      { "code": "{{testCode}}", "physicalStock": 1 },
      { "code": "{{testCode}}", "physicalStock": 2 }
    ]
  }
  ```
- **Respuesta esperada:** `{ "message": "No puedes enviar productos repetidos." }`
- **Código HTTP esperado:** **400**
- **Qué verifica:** Validación de negocio.

#### T33 · Revisar stock con un producto inexistente

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/products/review-stock`
- **Headers:** `Content-Type: application/json`, `Authorization: Bearer {{token}}`
- **Body:**

  ```json
  {
    "products": [
      { "code": "{{testCode}}", "physicalStock": 1 },
      { "code": "NO-EXISTE", "physicalStock": 2 }
    ]
  }
  ```
- **Respuesta esperada:** `{ "message": "Uno o más productos no existen o están inactivos." }`
- **Código HTTP esperado:** **404**
- **Qué verifica:** Transacción: el stock de {{testCode}} NO cambia (verificar con T20).

### Ventas y checkout

#### T34 · Checkout correcto

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/sales/checkout`
- **Headers:** `Content-Type: application/json`
- **Body:**

  ```json
  {
    "cart": [
      { "productId": {{testProductId}}, "quantity": 1 }
    ]
  }
  ```
- **Respuesta esperada:** `{ "url": "https://www.mercadopago.com.ar/checkout/v1/redirect?pref_id=..." }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Crea la venta PENDING con sus items y la preferencia de Mercado Pago. Requiere MP_ACCESS_TOKEN de PRUEBA; sin token ver T38.

#### T35 · Checkout con stock insuficiente

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/sales/checkout`
- **Headers:** `Content-Type: application/json`
- **Body:**

  ```json
  {
    "cart": [
      { "productId": {{testProductId}}, "quantity": 9999 }
    ]
  }
  ```
- **Respuesta esperada:** `{ "message": "Stock insuficiente para Producto de prueba editado." }`
- **Código HTTP esperado:** **409**
- **Qué verifica:** Caso de stock insuficiente; no se crea la venta.

#### T36 · Checkout con producto inexistente

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/sales/checkout`
- **Headers:** `Content-Type: application/json`
- **Body:**

  ```json
  {
    "cart": [
      { "productId": 999999, "quantity": 1 }
    ]
  }
  ```
- **Respuesta esperada:** `{ "message": "Uno o más productos no existen" }`
- **Código HTTP esperado:** **404**
- **Qué verifica:** Caso de dato inexistente.

#### T37 · Checkout con carrito vacío

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/sales/checkout`
- **Headers:** `Content-Type: application/json`
- **Body:**

  ```json
  {
    "cart": []
  }
  ```
- **Respuesta esperada:** `{ "message": "El carrito no puede estar vacío" }`
- **Código HTTP esperado:** **400**
- **Qué verifica:** Validación.

#### T38 · Checkout sin Mercado Pago configurado

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/sales/checkout`
- **Headers:** `Content-Type: application/json`
- **Body:**

  ```json
  {
    "cart": [
      { "productId": {{testProductId}}, "quantity": 1 }
    ]
  }
  ```
- **Respuesta esperada:** `{ "message": "Mercado Pago no está configurado en el servidor (MP_ACCESS_TOKEN)" }`
- **Código HTTP esperado:** **502**
- **Qué verifica:** Solo aplica si el backend se levantó SIN MP_ACCESS_TOKEN (por ejemplo, el modo demo). La venta PENDING igual queda creada.

#### T39 · Historial de ventas

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/sales/history`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** `{ "history": [ { "date": "2026-11-27", "totalSales": 3, "totalAmount": 27300.00, "sales": [ { "id": ..., "status": "PAID", "items": [...], "payment": { "paymentMethod": "...", "createdAt": "...Z" } } ] } ] }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Ventas PAID agrupadas por día de Argentina, de la más reciente a la más antigua.

#### T40 · Historial sin token

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/sales/history`
- **Headers:** Ninguno
- **Body:** —
- **Respuesta esperada:** `{ "message": "No autorizado" }`
- **Código HTTP esperado:** **401**
- **Qué verifica:** Ruta protegida.

#### T41 · Estadísticas generales (heredadas de Node)

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/sales/statistics`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** `{ "totalSales": 56, "totalRevenue": 331450.00, "revenueByDay": [ { "date": "2026-...", "total": ... } ], "topProducts": [ { "name": "...", "quantity": 28 } ] }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Compatibilidad con el endpoint de Node (ahora solo ADMIN).

### Webhook de Mercado Pago (simulación local)

#### T42 · Webhook sin id de pago

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/payments/webhook`
- **Headers:** `Content-Type: application/json`
- **Body:**

  ```json
  {}
  ```
- **Respuesta esperada:** (cuerpo vacío)
- **Código HTTP esperado:** **200**
- **Qué verifica:** Notificaciones sin data.id se ignoran; siempre 200.

#### T43 · Webhook de otro tipo

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/payments/webhook`
- **Headers:** `Content-Type: application/json`
- **Body:**

  ```json
  {
    "type": "merchant_order",
    "data": { "id": "123" }
  }
  ```
- **Respuesta esperada:** (cuerpo vacío)
- **Código HTTP esperado:** **200**
- **Qué verifica:** Solo se procesan notificaciones de tipo payment.

#### T44 · Webhook con un pago inexistente

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/payments/webhook`
- **Headers:** `Content-Type: application/json`
- **Body:**

  ```json
  {
    "type": "payment",
    "data": { "id": "1" }
  }
  ```
- **Respuesta esperada:** (cuerpo vacío)
- **Código HTTP esperado:** **200**
- **Qué verifica:** El backend consulta el pago a Mercado Pago; al no existir, registra el error en el log y NO modifica ninguna venta. Responde 200 igual.

### Estadísticas

#### T45 · Resumen de la semana

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/summary?period=week`
- **Headers:** `Authorization: Bearer {{token}}`
- **Parámetros de consulta:** period = day | week | month | year
- **Body:** —
- **Respuesta esperada:** `{ "period": "week", "totalRevenue": 102400.00, "totalSales": 15, "averageTicket": 6826.67, "totalUnitsSold": 68 }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** SummaryCards: solo ventas PAID de los últimos 7 días.

#### T46 · Resumen del día / mes / año

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/summary?period=month`
- **Headers:** `Authorization: Bearer {{token}}`
- **Parámetros de consulta:** period
- **Body:** —
- **Respuesta esperada:** Misma estructura con los totales del mes
- **Código HTTP esperado:** **200**
- **Qué verifica:** Probar también period=day y period=year.

#### T47 · Evolución de ingresos (semana)

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/revenue?period=week`
- **Headers:** `Authorization: Bearer {{token}}`
- **Parámetros de consulta:** period
- **Body:** —
- **Respuesta esperada:** `{ "period": "week", "data": [ { "date": "22 Nov", "revenue": 600.00 }, ... 7 elementos ] }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** RevenueChart: un punto por día (los días sin ventas con 0).

#### T48 · Evolución de ingresos (año)

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/revenue?period=year`
- **Headers:** `Authorization: Bearer {{token}}`
- **Parámetros de consulta:** period
- **Body:** —
- **Respuesta esperada:** `{ "period": "year", "data": [ { "date": "Ene", "revenue": ... }, ..., { "date": "Nov", ... } ] }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Un punto por mes hasta el mes actual.

#### T49 · Productos más vendidos

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/top-products?period=month&limit=5`
- **Headers:** `Authorization: Bearer {{token}}`
- **Parámetros de consulta:** period, limit
- **Body:** —
- **Respuesta esperada:** `[ { "name": "Coca Cola 500ml", "quantity": 28 }, ... ]`
- **Código HTTP esperado:** **200**
- **Qué verifica:** TopProductsChart: ranking por unidades (limit 1–20, por defecto 5).

#### T50 · Ventas por estado

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/sale-status?period=month`
- **Headers:** `Authorization: Bearer {{token}}`
- **Parámetros de consulta:** period
- **Body:** —
- **Respuesta esperada:** `[ { "status": "PENDING", "quantity": 6 }, { "status": "PAID", "quantity": 56 }, { "status": "CANCELLED", "quantity": 1 }, { "status": "EXPIRED", "quantity": 1 } ]`
- **Código HTTP esperado:** **200**
- **Qué verifica:** SaleStatusChart: siempre los 4 estados.

#### T51 · Estado del inventario

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/stock`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** `[ { "status": "AVAILABLE", "quantity": 8 }, { "status": "LOW", "quantity": 2 }, { "status": "OUT_OF_STOCK", "quantity": 2 } ]`
- **Código HTTP esperado:** **200**
- **Qué verifica:** StockOverview: productos activos según su stock (bajo = 1 a 5).

#### T52 · Ingresos por categoría

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/categories?period=year`
- **Headers:** `Authorization: Bearer {{token}}`
- **Parámetros de consulta:** period
- **Body:** —
- **Respuesta esperada:** `[ { "category": "Snacks", "revenue": 356100.00 }, ... ]`
- **Código HTTP esperado:** **200**
- **Qué verifica:** CategoriesChart: cantidad × precio de venta.

#### T53 · Ventas por rango de fechas

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/by-date?from=2026-11-01&to=2026-11-28`
- **Headers:** `Authorization: Bearer {{token}}`
- **Parámetros de consulta:** from, to (YYYY-MM-DD)
- **Body:** —
- **Respuesta esperada:** `{ "from": "2026-11-01", "to": "2026-11-28", "revenue": 331450.00, "sales": 56, "units": 226, "days": [ { "date": "2026-11-02", ... } ] }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** DateAnalysis (rango): ambas fechas inclusive. Ajustar las fechas a las de tus datos.

#### T54 · Promedio por día de la semana

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/weekday-average?month=11&year=2026`
- **Headers:** `Authorization: Bearer {{token}}`
- **Parámetros de consulta:** month (1-12), year
- **Body:** —
- **Respuesta esperada:** `[ { "weekday": "lun", "revenue": 12888, "sales": 2.0, "units": 8.5 }, ... 7 elementos ]`
- **Código HTTP esperado:** **200**
- **Qué verifica:** DateAnalysis (mensual). Mes sin ventas o futuro → [].

#### T55 · Mejores días del mes

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/best-day?month=11&year=2026`
- **Headers:** `Authorization: Bearer {{token}}`
- **Parámetros de consulta:** month, year
- **Body:** —
- **Respuesta esperada:** `{ "revenue": { "date": "2026-11-26", "revenue": 33450.00, "sales": 5, "units": 22 }, "sales": {...}, "units": {...} }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** DateAnalysis (mensual). Mes sin ventas → los tres campos en null.

#### T56 · Período inválido

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/summary?period=decade`
- **Headers:** `Authorization: Bearer {{token}}`
- **Parámetros de consulta:** period
- **Body:** —
- **Respuesta esperada:** `{ "message": "El período debe ser day, week, month o year" }`
- **Código HTTP esperado:** **400**
- **Qué verifica:** Validación de parámetros.

#### T57 · Rango de fechas invertido

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/by-date?from=2026-11-20&to=2026-11-01`
- **Headers:** `Authorization: Bearer {{token}}`
- **Parámetros de consulta:** from, to
- **Body:** —
- **Respuesta esperada:** `{ "message": "La fecha 'from' no puede ser posterior a 'to'" }`
- **Código HTTP esperado:** **400**
- **Qué verifica:** Validación de parámetros.

#### T58 · Mes inválido

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/weekday-average?month=13&year=2026`
- **Headers:** `Authorization: Bearer {{token}}`
- **Parámetros de consulta:** month, year
- **Body:** —
- **Respuesta esperada:** `{ "message": "El mes debe estar entre 1 y 12" }`
- **Código HTTP esperado:** **400**
- **Qué verifica:** Validación de parámetros.

#### T59 · Parámetro obligatorio faltante

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/by-date?from=2026-11-01`
- **Headers:** `Authorization: Bearer {{token}}`
- **Parámetros de consulta:** from
- **Body:** —
- **Respuesta esperada:** `{ "message": "El parámetro 'to' es obligatorio" }`
- **Código HTTP esperado:** **400**
- **Qué verifica:** Validación de parámetros.

#### T60 · Estadísticas sin token

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/stock`
- **Headers:** Ninguno
- **Body:** —
- **Respuesta esperada:** `{ "message": "No autorizado" }`
- **Código HTTP esperado:** **401**
- **Qué verifica:** Acceso a ruta protegida.

#### T61 · Estadísticas con EMPLOYEE

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/statistics/stock`
- **Headers:** `Authorization: Bearer {{employeeToken}}`
- **Body:** —
- **Respuesta esperada:** `{ "message": "No tenés permisos para realizar esta operación" }`
- **Código HTTP esperado:** **403**
- **Qué verifica:** Solo ADMIN ve estadísticas.

### Errores generales y limpieza

#### T62 · Ruta inexistente

- **Método:** `GET`
- **Endpoint:** `http://localhost:8080/api/no-existe`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** `{ "message": "Recurso no encontrado" }`
- **Código HTTP esperado:** **404**
- **Qué verifica:** Manejo de rutas inexistentes (sin token responde 401 porque /api/** está protegido).

#### T63 · Eliminar producto con ventas

- **Método:** `DELETE`
- **Endpoint:** `http://localhost:8080/api/products/{{productId}}`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** `{ "message": "No se puede eliminar un producto con ventas registradas. Ocultalo en su lugar." }`
- **Código HTTP esperado:** **409**
- **Qué verifica:** {{productId}} debe ser un producto que ya se vendió.

#### T64 · Eliminar el producto de prueba

- **Método:** `DELETE`
- **Endpoint:** `http://localhost:8080/api/products/{{testProductId}}`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** `{ "message": "Producto eliminado correctamente" }`
- **Código HTTP esperado:** **200**
- **Qué verifica:** Limpieza: borra el producto creado en T12. Si alguna prueba de checkout (T34 o T38) llegó a crear una venta con él, responde 409 (igual que T63): en ese caso, ocultarlo con T23.


### IA (Gemini)

> El botón **Consultar a la IA** de la pantalla Estadísticas usa este endpoint. Sin `GEMINI_API_KEY` en el backend, T68 responde 503 y el resto del sistema funciona igual. Con la key configurada (ver `backend-java/README.md`), responde 200 y **consume cuota de Gemini**.

#### T65 · IA sin token

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/ai/statistics-insights?period=week`
- **Headers:** —
- **Body:** —
- **Respuesta esperada:** `{ "message": "No autorizado" }`
- **Código HTTP esperado:** **401**
- **Qué verifica:** La IA tiene la misma protección que las estadísticas.

#### T66 · IA con EMPLOYEE

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/ai/statistics-insights?period=week`
- **Headers:** `Authorization: Bearer {{employeeToken}}`
- **Body:** —
- **Respuesta esperada:** `{ "message": "No tenés permisos para realizar esta operación" }`
- **Código HTTP esperado:** **403**
- **Qué verifica:** Solo un ADMIN puede consultar a la IA.

#### T67 · IA con período inválido

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/ai/statistics-insights?period=decade`
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** —
- **Respuesta esperada:** `{ "message": "El período debe ser day, week, month o year" }`
- **Código HTTP esperado:** **400**
- **Qué verifica:** El período se valida antes de llamar a Gemini (no se gasta cuota).

#### T68 · Consultar a la IA (ADMIN)

- **Método:** `POST`
- **Endpoint:** `http://localhost:8080/api/ai/statistics-insights?period=week` (probar también `day`, `month` y `year`)
- **Headers:** `Authorization: Bearer {{token}}`
- **Body:** — (las cifras las calcula el backend; el frontend solo manda el período)
- **Respuesta esperada con `GEMINI_API_KEY`:**
  ```json
  { "period": "week", "from": "2026-11-23", "to": "2026-11-29",
    "summary": "En los últimos 7 días ... \n- Reponer primero ... \n- ..." }
  ```
- **Respuesta esperada sin `GEMINI_API_KEY`:** `{ "message": "La consulta a la IA no está disponible: falta configurar GEMINI_API_KEY en el servidor." }`
- **Código HTTP esperado:** **200** con key, **503** sin key. Otros posibles: **429** (límite de uso), **504** (timeout), **502** (respuesta vacía, key o modelo inválidos).
- **Qué verifica:** `from` y `to` corresponden al período; el texto es breve, tiene 2 o 3 consejos y solo usa cifras que aparecen en la pantalla de Estadísticas.

---

## 4.5 Mercado Pago: pruebas locales simuladas

No requieren credenciales ni generan pagos:

| Qué se prueba | Cómo |
|---|---|
| Que el checkout envía los datos correctos a Mercado Pago | Test automatizado `SaleControllerTest.checkoutCreaVentaPendienteYDevuelveUrlDeMercadoPago` (verifica `external_reference`, items, `back_urls`, `notification_url`). |
| Confirmación del pago, idempotencia y rollback | `PaymentWebhookTest` (Mercado Pago simulado devuelve pagos `approved`/`pending` con distintos montos). |
| Que el webhook nunca responde un error | Casos manuales T42, T43 y T44. |
| Falta de configuración | Caso manual T38 (backend sin `MP_ACCESS_TOKEN`). |

## 4.6 Mercado Pago: pruebas reales con credenciales de prueba

> Usar **solo** credenciales de **prueba** (*Tus integraciones → Credenciales de prueba* en el panel de desarrolladores de Mercado Pago) y **usuarios de prueba**. **Nunca** usar el token de producción ni tarjetas reales.

1. Definir `MP_ACCESS_TOKEN` con el token de prueba (empieza con `TEST-`).
2. Mercado Pago necesita llegar al webhook desde Internet. Exponer el puerto 8080 con un túnel, por ejemplo `ngrok http 8080`, y definir `BACKEND_URL` con la URL HTTPS que da el túnel.
3. Levantar el backend y el frontend (`VITE_API_URL=http://localhost:8080/api`).
4. Desde el frontend, agregar productos al carrito y pagar (T34). Se abre el checkout de Mercado Pago en modo prueba.
5. Ingresar con el **comprador de prueba** y pagar con una de las **tarjetas de prueba** publicadas en la documentación de Mercado Pago (cada titular de prueba simula un resultado distinto: aprobado, rechazado...).
6. Verificar:
   - En el log del backend, que llegó la notificación al webhook.
   - En la base: `Sale.status = 'PAID'`, una fila nueva en `Payment` y el stock descontado.
   - `GET /api/sales/history` muestra la venta. Las estadísticas la incluyen.
7. Repetir con un pago **rechazado**: la venta queda `PENDING` y el stock no cambia.

---

## 4.7 Checklist final

- [ ] `mvnw.cmd test` → 92 tests sin fallos.
- [ ] El backend arranca con MySQL y `.env`, sin errores en el log.
- [ ] Login y `/me` funcionan desde el frontend (`/admin/login`).
- [ ] Productos, stock, revisión de stock e historial funcionan desde el panel de administración.
- [ ] La pantalla **Estadísticas** muestra datos reales en los 4 períodos, y el análisis por fecha en "Este mes".
- [ ] **Consultar a la IA**: al tocar el botón se deshabilita mientras carga; sin key muestra el error con "Reintentar"; con key muestra el resumen; al cambiar el filtro la respuesta anterior desaparece.
- [ ] El checkout redirige a Mercado Pago (con un token de prueba).
- [ ] El webhook confirma el pago (con túnel y token de prueba).
