# MediAlerta — Notificaciones Médicas por Correo

Aplicación web full-stack desarrollada con **SDD (Spec-Driven Development)**: **Angular 18**, **Spring Boot 3.3.5 (Java 17)**, **MySQL 8** y **Cloudflare Workers + SendGrid**, desplegada mediante CLI.

```text
Asistente → Angular → Spring Boot + MySQL → Cloudflare Worker → SendGrid
```

## Especificaciones SDD (`Docs/Specs/`)

Cada spec tiene `spec.md` (qué), `plan.md` (cómo) y `tasks.md` (tareas).

| Spec | Contenido |
| :--- | :--- |
| [001 — Temática y requisitos](Docs/Specs/001-tematica-y-requisitos/spec.md) | Producto, historias de usuario y comportamiento de la interfaz |
| [002 — Base de datos MySQL](Docs/Specs/002-base-de-datos-mysql/spec.md) | Tabla `plantillas`, JPA y plantillas médicas |
| [003 — API y Worker](Docs/Specs/003-api-backend-y-worker/spec.md) | Contratos REST, seguridad y pruebas locales |
| [004 — Frontend Angular](Docs/Specs/004-frontend-angular/spec.md) | Interfaz MediAlerta y entornos |
| [005 — Despliegue CLI](Docs/Specs/005-despliegue-cli/spec.md) | Docker, Railway, Cloudflare y pruebas de humo |

## Estructura

| Carpeta | Tecnología | Responsabilidad |
| :--- | :--- | :--- |
| `backend/` | Spring Boot + JPA + MySQL | Plantillas, validación y cliente hacia el Worker |
| `frontend/` | Angular 18 + Nginx | Formulario y selector de plantillas |
| `worker/` | Cloudflare Worker (JS) | Custodia de la API key y envío por SendGrid |
| `Docs/Specs/` | Markdown | Especificaciones SDD |

## Endpoints

- `GET /api/plantillas` — Lista las plantillas médicas.
- `GET /api/plantillas/{id}` — Obtiene una plantilla.
- `POST /api/emails/send` — Valida y envía el correo vía Worker.

## Ejecución Local (resumen)

1. MySQL Server 8 activo en el PC (usuario `root`).
2. Worker: `cd worker` → `npx wrangler dev` (requiere `.dev.vars`).
3. Backend: `cd backend` → definir `SPRING_DATASOURCE_PASSWORD` y `WORKER_SECRET` → `mvn spring-boot:run`.
4. Frontend: `cd frontend` → `npm install` → `npm start` → `http://localhost:4200`.

Detalle completo en la [Spec 003](Docs/Specs/003-api-backend-y-worker/plan.md).

## URLs en Producción

| Componente | Plataforma | URL |
| :--- | :--- | :--- |
| Frontend | Railway | `https://<pendiente-frontend>.up.railway.app` |
| Backend | Railway | `https://<pendiente-backend>.up.railway.app` |
| Base de datos | Railway MySQL | Red interna |
| Worker | Cloudflare | `https://email-worker.<pendiente>.workers.dev` |

## Equipo

| Integrante | Responsabilidad |
| :--- | :--- |
| Integrante 1 | Backend, MySQL y Worker (Specs 001 a 003) |
| Integrante 2 | Frontend y despliegue (Specs 004 y 005) |
