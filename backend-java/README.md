# Zapi – Backend Java (Spring Boot)

Backend de Zapi migrado de Node.js + Express a **Java 21 + Spring Boot 4**. Expone la misma API que usaba el frontend y agrega los endpoints de **estadísticas**.

> La documentación completa para estudiar el backend está en [`../docs`](../docs/README.md).

## Requisitos

- **JDK 21 o superior** (el proyecto compila con `release 21`).
- **MySQL 8** con la base creada por las migraciones de Prisma (`backend/prisma/migrations`). No hace falta instalar Maven, porque el proyecto incluye el *wrapper* `mvnw`.

## Configuración

1. Copiar `.env.example` como `.env` (en esta carpeta) y completar los valores.
2. Variables principales:

| Variable | Para qué sirve |
|---|---|
| `DATABASE_URL` | Conexión MySQL. Acepta `mysql://user:pass@host:3306/db` (formato de Prisma) o `jdbc:mysql://...` junto con `DB_USERNAME`/`DB_PASSWORD`. |
| `JWT_SECRET` | Clave para firmar los tokens. **Mínimo 32 caracteres.** |
| `JWT_EXPIRES_IN` | Duración del token (`8h`, `30m`, `1d`). |
| `MP_ACCESS_TOKEN` | Token de Mercado Pago. En desarrollo, el de **prueba**. |
| `FRONTEND_URL` | URL del frontend (CORS y `back_urls` de Mercado Pago). |
| `BACKEND_URL` | URL pública del backend (`notification_url` del webhook). |
| `PORT` | Puerto HTTP (por defecto `8080`). |

Perfiles: `dev` (por defecto, muestra el SQL en la consola) y `prod` (`SPRING_PROFILES_ACTIVE=prod`).

## Ejecutar

```bash
# Windows
mvnw.cmd spring-boot:run
# Linux / macOS
./mvnw spring-boot:run
```

La API queda en `http://localhost:8080/api`. En el frontend hay que configurar `VITE_API_URL=http://localhost:8080/api`.

### Modo demo, sin MySQL

Levanta el backend con una base H2 en memoria y datos de ejemplo de todo el año. Sirve para probar el frontend o para la exposición:

```bash
mvnw.cmd spring-boot:test-run
```

El usuario de demo está definido en `src/test/java/com/zapi/backend/demo/DemoDataConfig.java`. Los datos se pierden al detener el backend.

### Crear un administrador (equivale a `npm run create:admin`)

```bash
mvnw.cmd -DskipTests package
java -jar target/backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=create-admin
```

Pide el usuario y la contraseña (mínimo 8 caracteres) y guarda el hash BCrypt.

## Tests

```bash
mvnw.cmd test
```

Los 92 tests usan una base H2 en memoria, Mercado Pago y Gemini simulados, así que **no** tocan la base real, no hacen pagos ni consultan a la IA. Para ejecutar el build se usa la variable `JAVA_HOME` apuntando a un JDK 21+.

## Estructura

El código está organizado **por módulo (dominio)**: cada carpeta tiene su controller, service,
repositorio, entidades y DTOs. Lo que usan varios módulos está en `shared/`.

```
src/main/java/com/zapi/backend
├── shared/        Común a todos los módulos
│   ├── config/      AppProperties, SecurityConfig (rutas y roles), DatabaseConfig, TimeConfig
│   ├── security/    JWT: generación, validación, filtro y respuestas 401/403
│   ├── exception/   ApiException + GlobalExceptionHandler (formato { "message": "..." })
│   ├── dto/         MessageResponse
│   └── time/        BusinessTime (fechas en hora de Argentina)
├── auth/          Login y /me
├── users/         User, Role, UserRepository y CreateAdminRunner
├── products/      Productos (catálogo, alta, edición, ocultar/restaurar)
├── stock/         Carga y revisión de stock
├── sales/         Checkout, historial, Sale, SaleItem y sus repositorios
├── payments/      Webhook, Payment y cliente de Mercado Pago (mercadopago/)
├── statistics/    Endpoints de estadísticas
└── ai/            Consejos con IA (Gemini) sobre las estadísticas
```

## IA (Gemini)

`POST /api/ai/statistics-insights?period=day|week|month|year` (solo ADMIN) arma un resumen breve
con 2 o 3 consejos a partir de las estadísticas del período. Las cifras las calcula el backend con
`StatisticsService` y a Gemini solo se le mandan datos agregados (nunca usuarios ni pagos).

Configuración (solo en el backend, por variable de entorno o en `backend-java/.env`):

| Variable | Obligatoria | Descripción |
|---|---|---|
| `GEMINI_API_KEY` | Sí, para usar la IA | Key de Google AI Studio. Sin ella el resto funciona y el botón responde 503. |
| `GEMINI_MODEL` | No | Por defecto `gemini-3.5-flash-lite`. |
| `GEMINI_TIMEOUT_SECONDS` | No | Por defecto 30. |

El prompt está en `src/main/resources/prompts/statistics-insights.md`.
