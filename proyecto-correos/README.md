# Sistema de Envío de Correos y Notificaciones

Aplicación web full-stack desarrollada bajo enfoque **SDD (Spec-Driven Development)** con **Angular 18**, **Spring Boot 3.3.5**, **MySQL** y **Cloudflare Workers + SendGrid**, desplegada íntegramente mediante CLI.

```text
Usuario → Angular (Frontend) → Spring Boot + MySQL (Backend) → Cloudflare Worker → SendGrid
```

## Documentación SDD (`Docs/Specs/`)

- **[SPEC-01: Especificación Funcional, Contratos y Persistencia MySQL](Docs/Specs/spec_01_funcional_y_mysql.md)** — Arquitectura, esquema de base de datos (`plantillas`), contratos REST y criterios de aceptación.
- **[SPEC-02: Especificación de Infraestructura y Despliegue por CLI](Docs/Specs/spec_02_despliegue_cli.md)** — Configuración de variables/secretos, comandos `wrangler` y `railway` CLI, pruebas de humo y reparto de tareas en pareja.

## URLs en Producción

| Componente | Plataforma | URL Pública |
| :--- | :--- | :--- |
| **Frontend (Angular)** | Railway | `https://<pendiente-frontend>.up.railway.app` |
| **Backend (Spring Boot)** | Railway | `https://<pendiente-backend>.up.railway.app` |
| **Base de Datos** | Railway (MySQL) | Interna en proyecto Railway |
| **Serverless (Worker)** | Cloudflare Workers | `https://email-worker.<pendiente>.workers.dev` |

## Estructura del Proyecto

| Carpeta | Tecnología | Responsabilidad |
| :--- | :--- | :--- |
| `Docs/Specs/` | Markdown (SDD) | Especificaciones funcionales, de datos y de despliegue |
| `frontend/` | Angular 18 | Formulario reactivo y selector de plantillas |
| `backend/` | Spring Boot 3.3 + JPA + MySQL | Validación, consulta de plantillas en MySQL y cliente hacia el Worker |
| `worker/` | Cloudflare Worker (JS) | Custodia segura de `SENDGRID_API_KEY` y envío hacia SendGrid |

## Endpoints Disponibles

- `GET /api/plantillas` — Lista las plantillas almacenadas en MySQL.
- `GET /api/plantillas/{id}` — Obtiene una plantilla específica por identificador.
- `POST /api/emails/send` — Valida los datos y despacha el correo a través del Cloudflare Worker.

## Resumen de Despliegue por CLI

1. **Cloudflare Worker (`worker/`):**
   ```bash
   npx wrangler login
   npx wrangler secret put SENDGRID_API_KEY
   npx wrangler secret put FROM_EMAIL
   npx wrangler secret put WORKER_SECRET
   npx wrangler deploy
   ```
2. **Base de datos, Backend y Frontend (Railway):**
   ```bash
   railway login
   railway init
   railway add --database mysql
   railway up
   railway domain
   ```
   *(Ver detalle completo de variables y pasos por servicio en [SPEC-02](Docs/Specs/02-spec-despliegue-cli.md)).*