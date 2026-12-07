# Spec 005: Despliegue en la Nube por CLI

- **Estado:** Aprobado
- **Depende de:** Specs 002, 003 y 004
- **Fecha de sustentación:** Lunes, 7 de diciembre de 2026

## Propósito

Desplegar todo el sistema en la nube usando solo herramientas CLI, de forma que funcione igual que en local.

## Historia de Usuario

### HU-06 — Sistema disponible en internet (Prioridad P1)
Como consultorio, quiero que MediAlerta esté accesible desde una URL pública.

- **Dado** el sistema desplegado, **cuando** abro la URL del frontend, **entonces** puedo enviar una notificación real.

## Requisitos

- **RD-01** El Worker se despliega en Cloudflare con `wrangler`.
- **RD-02** MySQL, backend y frontend se despliegan en Railway con `railway` CLI.
- **RD-03** Backend y frontend usan Docker; el frontend se sirve con Nginx.
- **RD-04** Ningún secreto queda en el repositorio (`.gitignore` obligatorio).
- **RD-05** Los pasos que requieren iniciar sesión los ejecutan los integrantes.

## Topología

| Capa | Plataforma | Carpeta |
| :--- | :--- | :--- |
| Serverless | Cloudflare Workers | `worker/` |
| Base de datos | Railway MySQL 8 | — |
| Backend | Railway (Docker, Java 17) | `backend/` |
| Frontend | Railway (Docker, Nginx) | `frontend/` |

## Criterios de Aceptación (Pruebas de Humo)

1. `curl.exe https://<backend>.up.railway.app/api/plantillas` → `200` con las 3 plantillas médicas.
2. `POST https://<backend>.up.railway.app/api/emails/send` con datos válidos → `ok: true` y el correo llega.
3. En `https://<frontend>.up.railway.app` se elige una plantilla, se envía y aparece la alerta verde.
4. El README tiene las URLs reales.

## Distribución del Equipo

| Integrante | Specs | Responsabilidades |
| :--- | :--- | :--- |
| Integrante 1 | 001, 002, 003 | MySQL + JPA, plantillas, pruebas del backend y del Worker |
| Integrante 2 | 004, 005 | Interfaz, Dockerfiles, despliegue y pruebas de humo |
| Ambos | — | Prueba integrada y ensayo de la sustentación |