# SPEC-02: Especificación de Infraestructura, Despliegue por CLI y Trabajo en Pareja

- **Proyecto:** Sistema de Envío de Correos y Notificaciones (`proyecto-correos`)
- **Metodología:** Spec-Driven Development (SDD)
- **Fecha de sustentación:** Lunes, 7 de diciembre de 2026

---

## 1. Propósito y Alcance

Establecer la arquitectura de despliegue en la nube y los procedimientos reproducibles mediante **interfaz de línea de comandos (CLI)** para todos los componentes del sistema, así como la distribución de responsabilidades entre los dos integrantes del equipo.

### Plataformas definidas
1. **Cloudflare Workers (`wrangler` CLI):** Función serverless encargada del envío de correos vía SendGrid.
2. **Railway (`railway` CLI):** Alojamiento de la base de datos **MySQL**, el **Backend Spring Boot** y el **Frontend Angular**.

---

## 2. Topología de Servicios en la Nube

| Capa | Servicio / Plataforma | Artefacto de despliegue | Método CLI |
| :--- | :--- | :--- | :--- |
| **Serverless** | Cloudflare Workers (`email-worker`) | `worker/src/index.js` + `wrangler.toml` | `npx wrangler deploy` |
| **Base de Datos** | Railway MySQL | Servicio administrado MySQL 8 | `railway add --database mysql` |
| **Backend** | Railway Service (`backend`) | `backend/` + `Dockerfile` (Java 17 / Spring Boot) | `railway up` |
| **Frontend** | Railway Service (`frontend`) | `frontend/` (Angular 18 build producción) | `railway up` |

---

## 3. Matriz de Variables de Entorno y Secretos

### 3.1. Cloudflare Worker (Secretos cifrados vía `wrangler`)
| Variable | Descripción | Ejemplo / Origen |
| :--- | :--- | :--- |
| `SENDGRID_API_KEY` | API Key con permiso *Mail Send* de SendGrid | `SG.xxxxxxxxxxxx` |
| `FROM_EMAIL` | Correo remitente verificado en SendGrid | `notificaciones@tudominio.com` |
| `WORKER_SECRET` | Token compartido con Spring Boot (`X-Api-Secret`) | Cadena aleatoria segura |

### 3.2. Backend Spring Boot en Railway
| Variable | Descripción | Valor en producción |
| :--- | :--- | :--- |
| `SPRING_DATASOURCE_URL` | Cadena JDBC hacia MySQL de Railway | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}` |
| `SPRING_DATASOURCE_USERNAME` | Usuario de MySQL | `${{MySQL.MYSQLUSER}}` |
| `SPRING_DATASOURCE_PASSWORD` | Contraseña de MySQL | `${{MySQL.MYSQLPASSWORD}}` |
| `WORKER_URL` | URL pública generada por `wrangler deploy` | `https://email-worker.<subdominio>.workers.dev` |
| `WORKER_SECRET` | Misma clave configurada en el Worker | Mismo valor de `WORKER_SECRET` |
| `CORS_ALLOWED_ORIGIN` | URL pública del frontend en Railway | `https://<frontend>.up.railway.app` |

### 3.3. Frontend Angular
- El servicio `EmailService` (`frontend/src/app/services/email.service.ts`) debe apuntar a la URL pública del backend en Railway (`https://<backend>.up.railway.app/api`) antes de compilar y desplegar.

---

## 4. Secuencia Oficial de Despliegue por CLI

### Paso 1: Despliegue del Worker en Cloudflare
Ejecutar dentro de `proyecto-correos/worker/`:

```bash
npm install
npx wrangler login
npx wrangler secret put SENDGRID_API_KEY
npx wrangler secret put FROM_EMAIL
npx wrangler secret put WORKER_SECRET
npx wrangler deploy
```

### Paso 2: Inicialización del proyecto y MySQL en Railway
Ejecutar desde `proyecto-correos/`:

```bash
railway login
railway init
railway add --database mysql
```

### Paso 3: Despliegue del Backend (Spring Boot) en Railway
1. Crear/vincular el servicio del backend en Railway (`railway service`).
2. Configurar las variables de entorno vía CLI:
   ```bash
   railway variables --set "WORKER_URL=https://email-worker.<subdominio>.workers.dev"
   railway variables --set "WORKER_SECRET=<tu_worker_secret>"
   railway variables --set "CORS_ALLOWED_ORIGIN=https://<frontend>.up.railway.app"
   ```
3. Desplegar usando el `Dockerfile` del backend:
   ```bash
   railway up
   ```
4. Generar dominio público:
   ```bash
   railway domain
   ```

### Paso 4: Despliegue del Frontend (Angular) en Railway
1. Actualizar la URL de `api` en `frontend/src/app/services/email.service.ts` con el dominio público del backend obtenido en el Paso 3.
2. Vincular el servicio del frontend en Railway y desplegar por CLI:
   ```bash
   cd frontend
   npm install
   npm run build
   railway up
   railway domain
   ```

---

## 5. Pruebas de Humo en Producción (Smoke Tests)

Una vez desplegados los 4 componentes, validar el flujo completo ejecutando:

1. **Verificar lectura desde MySQL:**
   ```bash
   curl -i https://<backend>.up.railway.app/api/plantillas
   ```
   *Resultado esperado:* `200 OK` con el arreglo JSON de plantillas almacenadas en MySQL.

2. **Verificar envío completo (Backend → Worker → SendGrid):**
   ```bash
   curl -i -X POST https://<backend>.up.railway.app/api/emails/send \
     -H "Content-Type: application/json" \
     -d '{"to":"correo_prueba@gmail.com","subject":"Prueba Producción","message":"Despliegue CLI exitoso"}'
   ```
   *Resultado esperado:* `200 OK` con `{"ok":true,"mensaje":"Correo enviado correctamente"}` y recepción del correo en la bandeja de destino.

3. **Verificar interfaz web:**
   - Abrir `https://<frontend>.up.railway.app`, seleccionar una plantilla cargada desde MySQL, completar el destinatario y enviar.

---

## 6. Distribución de Trabajo en Parejas

| Responsable | Bloque asignado | Entregables verificables |
| :--- | :--- | :--- |
| **Integrante 1** | Persistencia Backend (`SPEC-01`) | Dependencias MySQL/JPA en `pom.xml`, entidad `Plantilla`, `PlantillaRepository`, carga inicial de plantillas y pruebas locales contra MySQL. |
| **Integrante 2** | Infraestructura y CLI (`SPEC-02`) | Despliegue del Worker (`wrangler`), creación de MySQL + servicios en Railway vía `railway` CLI, configuración de variables/CORS y actualización de URLs en `README.md`. |
| **Ambos** | Integración y Sustentación | Ejecución de *Smoke Tests* en producción y ensayo de demostración para el **lunes 7 de diciembre**. |