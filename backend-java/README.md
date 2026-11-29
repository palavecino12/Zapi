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

Los 78 tests usan una base H2 en memoria y Mercado Pago simulado, así que **no** tocan la base real ni hacen pagos. Para ejecutar el build se usa la variable `JAVA_HOME` apuntando a un JDK 21+.

## Estructura

```
src/main/java/com/zapi/backend
├── config/        Configuración (seguridad, CORS, base de datos, reloj, propiedades, crear admin)
├── controller/    Endpoints REST (reciben HTTP y devuelven JSON)
├── dto/           Objetos de entrada/salida de la API (records)
├── entity/        Entidades JPA mapeadas a las tablas de Prisma
├── exception/     ApiException + GlobalExceptionHandler (formato { "message": "..." })
├── integration/   Cliente de la API REST de Mercado Pago
├── repository/    Acceso a datos (Spring Data JPA)
├── security/      JWT: generación, validación y filtro
└── service/       Lógica de negocio
```
