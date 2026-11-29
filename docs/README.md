# Documentación del backend Java de Zapi

| # | Documento | Para qué sirve |
|---|---|---|
| 1 | [Inventario y decisiones de la migración](01-inventario-y-migracion.md) | Qué había en Node, en Java y en el frontend. Tabla de endpoints Node → Java, endpoints nuevos de estadísticas y diferencias con sus motivos. |
| 2 | [Documentación técnica](02-backend-java-documentacion-tecnica.md) | Para estudiar el backend: arquitectura (A), módulos (B) y explicación del código (C). |
| 3 | [División para la exposición](03-exposicion-division-equipo.md) | Tres partes con temas, archivos, ejemplos, demo y preguntas con respuestas. |
| 4 | [Pruebas](04-pruebas.md) | Tests automatizados y 64 casos de prueba manuales (Postman / Insomnia / Thunder Client). |
| — | [Colección Postman](postman/zapi-backend-java.postman_collection.json) | Los 64 casos listos para importar. |
| — | [Datos de prueba (SQL)](datos-de-prueba.sql) | Productos y ventas de ejemplo para una base MySQL de desarrollo. |

## Inicio rápido

```bash
# 1. Backend Java sin MySQL, con datos de demo (http://localhost:8080/api)
cd backend-java
mvnw.cmd spring-boot:test-run

# 2. Frontend apuntando al backend Java (en otra terminal)
cd frontend
copy .env.example .env.local     # VITE_API_URL=http://localhost:8080/api
npm install
npm run dev
```

Con MySQL, la configuración está en [`backend-java/README.md`](../backend-java/README.md).
