# Sistema de envío de correos por capas

```
Usuario → Angular (4200) → Spring Boot (8080) → Cloudflare Worker → SendGrid → Bandeja destino
```

| Carpeta     | Tecnología        | Responsabilidad                                         |
|-------------|-------------------|---------------------------------------------------------|
| `frontend/` | Angular 18        | Formulario y llamadas HTTP a Spring Boot                |
| `backend/`  | Spring Boot 3.3   | Validar, 2 controladores, reenviar al Worker            |
| `worker/`   | Cloudflare Worker | Guarda la API key de SendGrid y envía el correo         |

## ¿DÓNDE VA CADA CLAVE?

| Clave              | Dónde se guarda                                                                 | Quién la usa   |
|--------------------|---------------------------------------------------------------------------------|----------------|
| `SENDGRID_API_KEY` | **Solo en el Worker**: `npx wrangler secret put SENDGRID_API_KEY` (local: `worker/.dev.vars`) | Worker → SendGrid |
| `FROM_EMAIL`       | Worker: `npx wrangler secret put FROM_EMAIL`                                    | Worker         |
| `WORKER_SECRET`    | **En el Worker y en Spring Boot** (mismo valor). Spring: variable de entorno `WORKER_SECRET` (o `backend/src/main/resources/application.properties`) | Spring → Worker |
| (ninguna)          | Angular **no** lleva claves                                                     | —              |

## Requisitos
Node.js 18+, Java 17, Maven, cuenta de Cloudflare y de SendGrid.

## Paso 1: SendGrid
1. Crea la cuenta. 2. *Settings → Sender Authentication → Single Sender Verification* y confirma el correo.
3. *Settings → API Keys → Create API Key* (Restricted, solo **Mail Send**). Copia la clave (solo se muestra una vez).

## Paso 2: Worker
```bash
cd worker
npm install
npx wrangler login
npx wrangler secret put SENDGRID_API_KEY   # pega tu clave SG.xxx
npx wrangler secret put WORKER_SECRET      # inventa una cadena larga
npx wrangler secret put FROM_EMAIL         # remitente verificado
npx wrangler deploy                        # te da la URL .workers.dev
```
Probar solo el Worker:
```bash
curl -X POST https://email-worker.TU_USUARIO.workers.dev \
  -H "Content-Type: application/json" -H "X-Api-Secret: TU_WORKER_SECRET" \
  -d '{"to":"tucorreo@gmail.com","subject":"Prueba","message":"Hola"}'
```

## Paso 3: Spring Boot
```bash
cd backend
export WORKER_URL=https://email-worker.TU_USUARIO.workers.dev
export WORKER_SECRET=la_misma_cadena_del_worker
mvn spring-boot:run
```
(En Windows PowerShell: `$env:WORKER_URL="..."; $env:WORKER_SECRET="..."`.)

Endpoints:
- `POST /api/emails/send` (EmailController)
- `GET /api/plantillas` y `GET /api/plantillas/{id}` (PlantillaController)

Probar sin Angular:
```bash
curl -X POST http://localhost:8080/api/emails/send -H "Content-Type: application/json" \
  -d '{"to":"tucorreo@gmail.com","subject":"Hola","message":"Prueba"}'
```

## Paso 4: Angular
```bash
cd frontend
npm install
npm start        # abre http://localhost:4200
```

## Pruebas del flujo completo
| Caso                         | Resultado esperado                         |
|------------------------------|--------------------------------------------|
| Datos válidos                | 200 y correo en la bandeja (revisa spam)   |
| Correo con formato inválido  | 400 desde Spring (validación)              |
| WORKER_SECRET incorrecto     | 502 desde Spring (el Worker responde 401)  |
| Remitente no verificado      | 502 (SendGrid rechaza)                     |

## Problemas comunes
- **Error CORS:** Spring debe estar en marcha y `cors.allowed-origin` debe ser `http://localhost:4200`.
- **No llega el correo:** revisa spam y que `FROM_EMAIL` esté verificado en SendGrid.
- **401 del Worker:** el `WORKER_SECRET` de Spring no coincide con el del Worker.
