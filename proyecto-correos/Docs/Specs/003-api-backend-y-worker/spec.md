# Spec 003: API REST del Backend e Integración con el Worker

- **Estado:** Aprobado
- **Depende de:** Spec 002
- **Alcance:** `backend/` (un cambio pequeño) y verificación de `worker/`

## Propósito

Definir los contratos de comunicación del sistema y garantizar que el envío de correos funcione de forma segura de extremo a extremo. Los endpoints y el Worker ya existen; esta spec fija su contrato y agrega un manejo de errores faltante.

## Historia de Usuario

### HU-05 — Envío seguro de notificaciones (Prioridad P1)
Como asistente, quiero que el correo llegue al paciente y que la clave de SendGrid nunca quede expuesta.

- **Dado** datos válidos, **cuando** se envía, **entonces** el paciente recibe el correo.
- **Dado** una petición al Worker sin el secreto correcto, **cuando** llega, **entonces** se rechaza.

## Contratos del Backend

| Endpoint | Respuestas |
| :--- | :--- |
| `GET /api/plantillas` | `200` arreglo de `{id, nombre, subject, message}` |
| `GET /api/plantillas/{id}` | `200` una plantilla · `404` cuerpo vacío |
| `POST /api/emails/send` | Ver abajo |

**`POST /api/emails/send`** — Body: `{ "to", "subject", "message" }`
- Validación: `to` obligatorio y con formato de correo; `subject` obligatorio, máx. 200; `message` obligatorio, máx. 5000.
- `200` → `{"ok": true, "mensaje": "Correo enviado correctamente"}`
- `400` → `{"ok": false, "errores": {"campo": "mensaje"}}`
- `502` → `{"ok": false, "error": "No se pudo enviar el correo. Revisa el Worker y SendGrid."}`
- `500` → `{"ok": false, "error": "Ocurrió un error interno en el servidor."}` **(nuevo)**

## Contrato Backend → Worker

- `POST {WORKER_URL}`, headers `Content-Type: application/json` y `X-Api-Secret: {WORKER_SECRET}`.
- Worker: `200` enviado · `400` datos inválidos · `401` secreto incorrecto · `405` método no permitido · `502` SendGrid rechazó.
- Cualquier fallo del Worker llega al usuario como `502` con el mensaje genérico (no se muestra el detalle técnico).

## Requisitos de Seguridad

- **RS-01** `SENDGRID_API_KEY` solo existe en el Worker (secreto de Cloudflare o `.dev.vars` local, que no se sube a Git).
- **RS-02** `WORKER_SECRET` es idéntico en el Worker y en el backend.
- **RS-03** `FROM_EMAIL` es un remitente verificado en SendGrid.

## Criterios de Aceptación

1. `POST` válido → `200` y el correo llega (revisar también spam).
2. `"to": "correo-malo"` → `400` con `errores.to`, sin llamar al Worker.
3. `WORKER_SECRET` distinto entre backend y Worker → `502` genérico.
4. Worker apagado → `502` genérico.
5. `mvn clean package` compila sin errores.