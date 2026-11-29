# 1. Inventario de funcionalidades y decisiones de la migración

Este documento resume el análisis previo a la migración: qué hacía el backend Node.js, qué tenía el backend Java inicial, qué pedía el frontend y cómo se resolvió cada diferencia.

---

## 1.1 Punto de partida

| Carpeta | Estado inicial |
|---|---|
| `backend/` (Node.js + Express + Prisma) | Backend en producción. Tiene 5 módulos: `auth`, `product` (incluye stock), `sales`, `payment` (webhook) y un script `createAdmin`. |
| `backend-java/` (Spring Boot 4.1, Java 21) | Prototipo con CRUD básico de productos en `/api/products`: listar todos, buscar por código, crear, borrar por id y editar por id. Sin seguridad, sin manejo de errores y con contratos distintos a los que usa el frontend. |
| `frontend/` (React + Vite) | Consume `VITE_API_URL + /products`, `/auth`, `/sales`. La pantalla de **Estadísticas** usaba **datos simulados** (`features/statistics/moks`). |

### Base de datos (tablas creadas por Prisma)

| Tabla | Columnas relevantes |
|---|---|
| `Product` | `id`, `code` (UNIQUE), `name`, `price` DECIMAL(10,2), `stock`, `createdAt`, `category`, `isActive` |
| `Sale` | `id`, `total` DECIMAL(10,2), `status` ENUM(PENDING, PAID, CANCELLED, EXPIRED), `createdAt` |
| `SaleItem` | `id`, `quantity`, `priceAtSale`, `saleId` → Sale, `productId` → Product |
| `Payment` | `id`, `providerPaymentId` (UNIQUE), `amount`, `paymentMethod`, `saleId` (UNIQUE) → Sale, `createdAt` |
| `User` | `id`, `username` (UNIQUE), `passwordHash`, `role` ENUM(ADMIN, EMPLOYEE), `isActive`, `createdAt`, `updatedAt` |

El backend Java **no modifica la estructura** (`spring.jpa.hibernate.ddl-auto=none`). Las migraciones siguen siendo las de Prisma.

---

## 1.2 Inventario de endpoints: Node.js → Java

> En Java todas las rutas tienen el prefijo **`/api`**, así que el frontend usa `VITE_API_URL=http://localhost:8080/api`. El resto de la ruta, el método, el body, la respuesta, los códigos HTTP y los mensajes son **iguales** a los de Node.

| Funcionalidad | Node.js | Java | Acceso |
|---|---|---|---|
| Login | `POST /auth/login` | `POST /api/auth/login` | Público |
| Usuario de la sesión | `GET /auth/me` | `GET /api/auth/me` | Con token |
| Productos del cliente (activos con stock) | `GET /products` | `GET /api/products` | Público |
| Producto por código (escáner) | `GET /products/:code` | `GET /api/products/{code}` | Público |
| Todos los productos | `GET /products/all` | `GET /api/products/all` | ADMIN |
| Productos ocultos | `GET /products/inactive` | `GET /api/products/inactive` | ADMIN |
| Crear producto | `POST /products` | `POST /api/products` | ADMIN |
| Editar nombre y precio | `PUT /products/:code` | `PUT /api/products/{code}` | ADMIN |
| Ocultar producto | `PATCH /products/:code` | `PATCH /api/products/{code}` | ADMIN |
| Restaurar producto | `PATCH /products/:code/restore` | `PATCH /api/products/{code}/restore` | ADMIN |
| Sumar stock | `PATCH /products/:code/stock` | `PATCH /api/products/{code}/stock` | ADMIN |
| Revisión de stock físico | `POST /products/review-stock` | `POST /api/products/review-stock` | ADMIN |
| Checkout (Mercado Pago) | `POST /sales/checkout` | `POST /api/sales/checkout` | Público |
| Historial de ventas | `GET /sales/history` | `GET /api/sales/history` | ADMIN |
| Estadísticas generales | `GET /sales/statistics` | `GET /api/sales/statistics` | ADMIN (ver D5) |
| Webhook de Mercado Pago | `POST /payments/webhook` | `POST /api/payments/webhook` | Público |
| Crear administrador | `npm run create:admin` | `java -jar ... --spring.profiles.active=create-admin` | Terminal |

### Endpoints del prototipo Java que se conservaron

| Endpoint | Qué pasó |
|---|---|
| `GET /api/products` | Ahora devuelve lo mismo que Node (activos con stock), porque es lo que espera el frontend. La lista completa pasó a `GET /api/products/all`. |
| `GET /api/products/code/{code}` | Se conserva: busca un producto por código, activo o inactivo. Requiere ADMIN. |
| `POST /api/products` | Se conserva con el contrato de Node (`{ "product": {...} }`), validaciones y respuesta 201. |
| `PUT /api/products/{id}` | **Reemplazado** por `PUT /api/products/{code}`: el frontend edita por código y las dos rutas no pueden convivir. |
| `DELETE /api/products/{id}` | Se conserva (ADMIN). Antes fallaba con un error 500 si el producto tenía ventas; ahora responde 409 y sugiere ocultarlo. |

---

## 1.3 Endpoints nuevos de estadísticas

Se identificaron leyendo los comentarios al final de cada componente de `frontend/src/features/statistics/components/` y lo que cada componente recibe por *props*.

| Componente | Necesita | Endpoint implementado | Respuesta |
|---|---|---|---|
| `SummaryCards` | Ingresos, ventas, ticket promedio y unidades del período | `GET /api/statistics/summary?period=` | `{ period, totalRevenue, totalSales, averageTicket, totalUnitsSold }` |
| `RevenueChart` | Ingresos agrupados por día (o por mes en el año) | `GET /api/statistics/revenue?period=` | `{ period, data: [{ date: "12 Nov", revenue }] }` |
| `TopProductsChart` | Ranking de productos por unidades | `GET /api/statistics/top-products?period=&limit=` | `[{ name, quantity }]` |
| `SaleStatusChart` | Cantidad de ventas por estado | `GET /api/statistics/sale-status?period=` | `[{ status, quantity }]` (los 4 estados) |
| `StockOverview` | Productos con stock disponible, bajo o agotado | `GET /api/statistics/stock` | `[{ status: AVAILABLE/LOW/OUT_OF_STOCK, quantity }]` |
| `CategoriesChart` | Ingresos por categoría | `GET /api/statistics/categories?period=` | `[{ category, revenue }]` |
| `DateAnalysis` (rango) | Totales entre dos fechas | `GET /api/statistics/by-date?from=&to=` | `{ from, to, revenue, sales, units, days: [...] }` |
| `DateAnalysis` (mensual) | Promedio por día de la semana | `GET /api/statistics/weekday-average?month=&year=` | `[{ weekday: "lun", revenue, sales, units }]` |
| `DateAnalysis` (mensual) | Mejor día por ingresos, ventas y unidades | `GET /api/statistics/best-day?month=&year=` | `{ revenue: {...}, sales: {...}, units: {...} }` |
| `PeriodFilter` | Valores del filtro | — | `period = day \| week \| month \| year` |

Reglas que se tomaron de los comentarios del frontend:

- Solo cuentan las ventas **PAID** para ingresos, ventas, unidades, productos y categorías.
- Los ingresos se calculan con `Sale.total` y se agrupan por `Sale.createdAt`.
- `averageTicket = totalRevenue / totalSales`. Si no hubo ventas, vale 0.
- `totalUnitsSold` es la suma de `SaleItem.quantity` de las ventas PAID.

Decisiones que el frontend no definía:

| Tema | Decisión |
|---|---|
| Períodos | `day` = hoy. `week` = últimos 7 días, incluido hoy. `month` = desde el 1° del mes. `year` = desde el 1° de enero. Todo se calcula en hora de Argentina. |
| Días sin ventas en el gráfico | Se devuelven con 0 para que la línea sea continua. Si en todo el período no hubo ventas, se devuelve `data: []` y el gráfico muestra "No hay ingresos disponibles". |
| Año | Un punto por mes, hasta el mes actual (los meses futuros no se muestran). |
| Stock bajo | Producto **activo** con stock entre 1 y `LOW_STOCK_THRESHOLD` (5 por defecto). Los productos ocultos no cuentan. |
| Ingresos por categoría | Suma de `cantidad × priceAtSale`, o sea el precio que tenía el producto al venderse. |
| Top productos | 5 por defecto (`limit` admite de 1 a 20). Se agrupan por producto y se ordenan por unidades. |
| Promedio por día de la semana | Mismo cálculo que hacía el frontend con los datos simulados: los días sin ventas cuentan como 0, el ingreso se redondea a pesos y ventas/unidades a 1 decimal. En el mes actual solo cuentan los días hasta hoy. |
| `CategoriesChart` | El componente existía pero no se mostraba. Se agregó a la página de Estadísticas con datos reales. |

### Zona horaria

Prisma guarda las fechas en **UTC**. Una venta del 20/11 a las 22:30 (Argentina) queda guardada como 21/11 01:30 UTC. Si se agrupara por la fecha UTC, aparecería un día después. Para evitarlo:

1. La JVM trabaja en UTC (`BackendJavaApplication`), así Hibernate lee exactamente lo que guardó Prisma.
2. `shared/time/BusinessTime` convierte cada fecha a `America/Argentina/Mendoza`, la misma zona que usaba Node en el historial, antes de agruparla.
3. Para consultar un rango, el inicio del día argentino se convierte a UTC (`startOfDayUtc`).

Hay tests que cubren exactamente este caso (`StatisticsControllerTest`, `SaleControllerTest`).

---

## 1.4 Diferencias con Node.js y decisiones tomadas

| # | Diferencia | Motivo |
|---|---|---|
| D1 | Prefijo `/api` en todas las rutas. | Ya lo usaba el prototipo Java, coincide con el README (`VITE_API_URL=.../api`) y con los comentarios de estadísticas (`/api/statistics/...`). Para el frontend solo cambia la variable `VITE_API_URL`. |
| D2 | Los precios e importes se devuelven como **número** (`1500.00`), no como texto. | Prisma devolvía los `Decimal` como texto, pero los tipos del frontend esperan `number`. El frontend funciona con ambos formatos (usa `Number(...)`). |
| D3 | Crear un producto cuyo código existe pero está **oculto** responde 409 "El producto ya existe". | En Node la verificación solo miraba los activos, y el INSERT fallaba por la restricción UNIQUE con un 500. |
| D4 | El carrito con el mismo `productId` repetido responde 400 "El carrito tiene productos repetidos". | Node respondía un 404 engañoso ("Uno o más productos no existen"). El carrito del frontend ya agrupa las cantidades. |
| D5 | `GET /api/sales/statistics` requiere ADMIN. | En Node era pública y exponía la facturación del kiosco a cualquiera. El frontend no la usa, porque usa `/api/statistics/*`. |
| D6 | Si falla Mercado Pago en el checkout se responde **502** con un mensaje claro. | En Node era un 500 genérico. |
| D7 | Un JSON mal formado responde 400. | En Node terminaba en 500 "Error interno del servidor". |
| D8 | Si falta `MP_ACCESS_TOKEN`, el backend **arranca igual** (avisa en el log) y el checkout responde 502. | Permite trabajar en el resto del sistema sin credenciales de Mercado Pago. Node no arrancaba. |
| D9 | Si falta `JWT_SECRET` o tiene **menos de 32 caracteres**, el backend **no arranca**. | HS256 exige claves de al menos 256 bits, y la librería JJWT lo controla. Si la clave actual de producción es más corta, hay que generar una nueva (las sesiones abiertas se cierran). |
| D10 | El webhook ignora notificaciones con `type` distinto de `payment` y también acepta `?data.id=` en la URL. | Evita consultar a Mercado Pago con ids de otro tipo (por ejemplo `merchant_order`). |
| D11 | `DATABASE_URL` acepta el formato de Prisma (`mysql://...`) además del JDBC. | Permite reutilizar el mismo `.env` de producción. Ver `shared/config/DatabaseConfig`. |
| D12 | Historial y estadísticas generales agrupan por día de **Argentina**. | En Node, `/sales/statistics` agrupaba por fecha UTC, que era un bug (el historial ya usaba Argentina). |
| D13 | Mercado Pago se consume con `RestClient` (API REST) en lugar del SDK. | Evita agregar una dependencia, permite simularlo fácilmente en los tests y deja a la vista qué se envía. |

Comportamientos que se mantuvieron **iguales a propósito**:

- El stock se descuenta **recién cuando Mercado Pago confirma el pago**, no en el checkout.
- La venta queda en `PENDING` hasta el webhook. Los estados `CANCELLED` y `EXPIRED` existen, pero todavía no hay ningún proceso que los asigne.
- El webhook **siempre** responde 200 y los errores se registran en el log.
- Los mensajes de error son los mismos que en Node, porque el frontend los muestra al usuario.

---

## 1.5 Cambios en el frontend

| Archivo | Cambio |
|---|---|
| `features/statistics/services/statisticsService.ts` | **Nuevo**. Una función por endpoint. Usa `authFetch`, que agrega el JWT. |
| `features/statistics/hooks/useStatistics.ts` | **Nuevo**. Carga en paralelo los datos del tablero según el período y maneja carga, error y cancelación. |
| `features/statistics/hooks/useDateAnalysis.ts` | **Nuevo**. `useMonthAnalysis` (promedios y mejores días) y `useRangeAnalysis` (totales por rango). |
| `features/statistics/types/statisticsTypes.ts` | **Nuevo**. Tipos de las respuestas. |
| `features/statistics/pages/Statistics.tsx` | Usa `useStatistics` en lugar de los mocks, pasa `loading` a cada componente, muestra `ErrorModal` y agrega `CategoriesChart`. |
| `features/statistics/components/DateAnalysis.tsx` | Los cálculos pasaron al backend. El componente consume los hooks y muestra carga y error. El mes y el rango por defecto son el mes actual (antes estaban fijos en noviembre de 2026). |
| `features/statistics/moks/*` | **Eliminados**, porque ya no se usan. Siguen en el historial de git. |
| `.env.example` / `.gitignore` | Ejemplo de `VITE_API_URL` apuntando al backend Java. |

No se modificaron estilos ni el diseño de los componentes. Lo único visual que se agregó son los estados de carga y error del análisis por fecha, con las mismas clases que el resto de la pantalla.

### Organización por módulos y módulo de IA

Después de la migración, el backend y el frontend se reorganizaron **por módulo (dominio)**, sin cambiar lógica, endpoints ni contratos:

- **Backend:** `auth`, `users`, `products`, `stock`, `sales`, `payments`, `statistics` y `ai`, más `shared/` (configuración, seguridad, errores, `MessageResponse` y `BusinessTime`). Ver [02 · A.2](02-backend-java-documentacion-tecnica.md#a2-organización-de-carpetas).
- **Frontend:** cada página pasó a `features/<módulo>/pages/` y lo común (`AdminHeader`, `Button`, `Header`, `Imput`, `Navbar`, `Home`, `NotFound`, `feedback/*`, `appLayout` y `authFetch`) a `shared/`.

| Archivo del frontend | Cambio |
|---|---|
| `features/ai/services/aiService.ts` | **Nuevo**. `POST /api/ai/statistics-insights?period=...` con `authFetch`. |
| `features/ai/hooks/useAiInsights.ts` | **Nuevo**. Consulta solo al tocar el botón. Al cambiar el filtro borra la respuesta y cancela la consulta en curso; descarta respuestas viejas. |
| `features/ai/components/AiInsightsCard.tsx` | **Nuevo**. Botón **Consultar a la IA**, estados de carga (botón deshabilitado), error con **Reintentar** y respuesta. |
| `features/statistics/pages/Statistics.tsx` | Muestra `AiInsightsCard` debajo del filtro de período. |

El endpoint nuevo es `POST /api/ai/statistics-insights?period=day|week|month|year` (solo ADMIN). Detalle en [02 · B.9](02-backend-java-documentacion-tecnica.md#b9-ia-consejos-sobre-las-estadísticas-gemini).

> **Producción:** para que el frontend use el backend Java hay que cambiar `VITE_API_URL` en Vercel a `https://<backend-java>/api`. Mercado Pago no requiere cambios en su panel: la `notification_url` se envía en cada preferencia (`BACKEND_URL/api/payments/webhook`).
