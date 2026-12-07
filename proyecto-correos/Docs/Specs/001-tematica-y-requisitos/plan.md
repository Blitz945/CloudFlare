# Plan 001: Contexto Técnico General

## Stack y Versiones

| Componente | Tecnología |
| :--- | :--- |
| Frontend | Angular 18 (standalone, formularios reactivos), servido con Nginx |
| Backend | Spring Boot 3.3.5, Java 17, Maven |
| Base de datos | MySQL 8 (local en el PC / Railway en producción) |
| Serverless | Cloudflare Worker (JavaScript) + SendGrid API v3 |
| Despliegue | `wrangler` CLI y `railway` CLI |

## Arquitectura

```text
Asistente → Angular → Spring Boot + MySQL → Cloudflare Worker → SendGrid
```

- El frontend **solo** llama al backend.
- El backend **solo** llama a MySQL y al Worker.
- `SENDGRID_API_KEY` vive **únicamente** en el Worker.

## Estrategia de Entornos

| Entorno | MySQL | Worker | Frontend → Backend |
| :--- | :--- | :--- | :--- |
| Local | MySQL Server en el PC (`root`, base `correos_db`) | `npx wrangler dev` (puerto 8787) | `http://localhost:8080/api` |
| Producción | Railway MySQL | Cloudflare (`workers.dev`) | `https://<backend>.up.railway.app/api` |

El cambio de entorno se hace solo con variables de entorno y archivos `environment` de Angular; el código es el mismo.

## Estructura Final del Repositorio

```text
proyecto-correos/
├── README.md
├── .gitignore
├── Docs/Specs/001 … 005/
├── backend/   (Spring Boot + Dockerfile)
├── frontend/  (Angular + Dockerfile + Nginx)
└── worker/    (Cloudflare Worker)
```

## Convenciones

- Paquete Java base: `com.ejemplo.correos`.
- Nombres de clases, métodos y mensajes en español (como el código existente).
- No renombrar clases, métodos ni propiedades existentes salvo que una spec lo indique.

## Orden de Implementación

001 → 002 → 003 → 004 → 005. No se empieza una spec sin cumplir los criterios de aceptación de la anterior.