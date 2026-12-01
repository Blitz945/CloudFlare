# SPEC-01: Especificación Funcional, Contratos REST y Persistencia en MySQL

- **Proyecto:** Sistema de Envío de Correos y Notificaciones (`proyecto-correos`)
- **Metodología:** Spec-Driven Development (SDD)
- **Estado:** Aprobado para implementación
- **Fecha:** 30 de noviembre de 2026

---

## 1. Propósito y Alcance

Definir el comportamiento funcional, los contratos de comunicación entre capas y el esquema de persistencia en **MySQL** mediante **Spring Data JPA**.

### Dentro del alcance
- Mantener la arquitectura desacoplada en 3 capas: **Frontend (Angular 18)** → **Backend (Spring Boot 3.3.5 + MySQL)** → **Serverless (Cloudflare Worker + SendGrid)**.
- Migrar las plantillas predefinidas que actualmente residen en memoria (`PlantillaService`) hacia una tabla `plantillas` en **MySQL**.
- Conservar exclusivamente los **3 endpoints REST** existentes sin añadir rutas adicionales.
- Validar entradas en cliente y servidor, y delegar el envío real de correos al Worker de Cloudflare autenticado por secreto compartido.

### Fuera del alcance
- Endpoints CRUD administrativos para crear, editar o eliminar plantillas desde la interfaz web.
- Tablas de historial o auditoría de correos enviados en base de datos.
- Autenticación de usuarios finales (login/JWT).

---

## 2. Arquitectura del Sistema

```text
[Usuario]
   │
   ▼
[Frontend: Angular 18]  ──(HTTP JSON / CORS)──►  [Backend: Spring Boot 3.3.5]
                                                       │               │
                                             (Spring Data JPA)   (RestClient + X-Api-Secret)
                                                       │               │
                                                       ▼               ▼
                                                [Base de Datos]  [Cloudflare Worker]
                                                   (MySQL 8)           │
                                                                 (Bearer API Key)
                                                                       │
                                                                       ▼
                                                                  [SendGrid API]
```

---

## 3. Modelo de Datos (MySQL + Spring Data JPA)

Para cumplir con la persistencia requerida por Spring Data JPA manteniendo el alcance mínimo funcional, se define **una única entidad** mapeada a MySQL:

### Tabla: `plantillas`

| Columna | Tipo SQL | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `VARCHAR(50)` | `PRIMARY KEY` | Identificador legible de la plantilla (ej. `bienvenida`). |
| `nombre` | `VARCHAR(100)` | `NOT NULL` | Nombre visible en el selector del frontend. |
| `subject` | `VARCHAR(200)` | `NOT NULL` | Asunto predefinido del correo. |
| `message` | `TEXT` | `NOT NULL` | Cuerpo predefinido del mensaje. |

### Artefactos mínimos en Backend (`com.ejemplo.correos`)
- **Entidad JPA:** `entity/Plantilla.java` (`@Entity`, `@Table(name = "plantillas")`).
- **Repositorio JPA:** `repository/PlantillaRepository.java` (`extends JpaRepository<Plantilla, String>`).
- **Carga inicial (Seed):** Al arrancar la aplicación (`CommandLineRunner` o `data.sql`), si la tabla `plantillas` está vacía, se insertan automáticamente los 3 registros base (`bienvenida`, `recordatorio`, `agradecimiento`) para garantizar disponibilidad inmediata tras el despliegue.

---

## 4. Contratos de la API REST

### 4.1. Listar todas las plantillas
- **Endpoint:** `GET /api/plantillas`
- **Descripción:** Consulta todas las plantillas almacenadas en MySQL y las retorna como lista de `PlantillaDto`.
- **Respuesta `200 OK`:**
  ```json
  [
    {
      "id": "bienvenida",
      "nombre": "Bienvenida",
      "subject": "¡Bienvenido!",
      "message": "Hola, gracias por registrarte. Estamos felices de tenerte con nosotros."
    }
  ]
  ```

### 4.2. Obtener una plantilla por ID
- **Endpoint:** `GET /api/plantillas/{id}`
- **Parámetro de ruta:** `id` (`String`)
- **Respuestas:**
  - `200 OK`: Retorna el objeto `PlantillaDto` correspondiente.
  - `404 Not Found`: Cuerpo vacío si el `id` no existe en MySQL.

### 4.3. Enviar notificación por correo
- **Endpoint:** `POST /api/emails/send`
- **Headers:** `Content-Type: application/json`
- **Cuerpo de petición (`EmailRequest`):**
  ```json
  {
    "to": "usuario@dominio.com",
    "subject": "Asunto de prueba",
    "message": "Contenido del mensaje"
  }
  ```
- **Reglas de validación (`@Valid`):**
  - `to`: obligatorio (`@NotBlank`) y formato de correo válido (`@Email`).
  - `subject`: obligatorio (`@NotBlank`), máximo 200 caracteres (`@Size(max = 200)`).
  - `message`: obligatorio (`@NotBlank`), máximo 5000 caracteres (`@Size(max = 5000)`).
- **Respuestas:**
  - `200 OK`:
    ```json
    { "ok": true, "mensaje": "Correo enviado correctamente" }
    ```
  - `400 Bad Request` (fallo de validación en Spring Boot):
    ```json
    { "ok": false, "errores": { "to": "El destinatario no es un correo válido" } }
    ```
  - `502 Bad Gateway` (error de comunicación o rechazo del Worker / SendGrid):
    ```json
    { "ok": false, "error": "No se pudo enviar el correo. Revisa el Worker y SendGrid." }
    ```

### 4.4. Contrato interno Backend → Cloudflare Worker
- **Endpoint:** `POST {WORKER_URL}`
- **Headers obligatorios:**
  - `Content-Type: application/json`
  - `X-Api-Secret: {WORKER_SECRET}`
- **Payload:** `{ "to": "...", "subject": "...", "message": "..." }`
- **Respuestas del Worker:**
  - `200 OK`: `{ "ok": true, "mensaje": "Correo enviado" }` (cuando SendGrid responde `202 Accepted`).
  - `401 Unauthorized`: Si `X-Api-Secret` no coincide con `env.WORKER_SECRET`.
  - `400 Bad Request`: Si el JSON es inválido o faltan campos.
  - `405 Method Not Allowed`: Si el método HTTP es distinto de `POST`.
  - `502 Bad Gateway`: Si SendGrid rechaza el envío.

---

## 5. Reglas de Seguridad y Configuración

1. **Aislamiento de credenciales:** La clave `SENDGRID_API_KEY` reside únicamente como secreto cifrado en Cloudflare Workers; nunca se expone en el repositorio, en Spring Boot ni en Angular.
2. **Autenticación servicio a servicio:** Spring Boot envía el encabezado `X-Api-Secret` en cada llamada al Worker; cualquier petición sin esa clave es rechazada con `401`.
3. **Política CORS:** `CorsConfig` habilita únicamente los métodos `GET` y `POST` sobre `/api/**` para el origen definido en `cors.allowed-origin`.

---

## 6. Criterios de Aceptación

- **Escenario 1 — Consulta de plantillas desde MySQL:**
  - **Dado** que la base de datos MySQL está conectada y contiene registros en la tabla `plantillas`,
  - **Cuando** Angular realiza `GET /api/plantillas`,
  - **Entonces** Spring Boot responde `200 OK` con las plantillas leídas desde MySQL y el selector del formulario las muestra.

- **Escenario 2 — Envío exitoso de correo:**
  - **Dado** un payload válido con destinatario, asunto y mensaje,
  - **Cuando** se ejecuta `POST /api/emails/send`,
  - **Entonces** Spring Boot reenvía la solicitud al Cloudflare Worker con `X-Api-Secret`, SendGrid acepta el correo (`202`) y el backend retorna `200 OK`.

- **Escenario 3 — Validación de datos inválidos:**
  - **Dado** un payload con un correo mal formado o campos vacíos,
  - **Cuando** se ejecuta `POST /api/emails/send`,
  - **Entonces** Spring Boot rechaza la petición con `400 Bad Request` sin invocar al Worker.

- **Escenario 4 — Protección del Worker:**
  - **Dado** una petición directa al Worker sin el encabezado `X-Api-Secret` correcto,
  - **Cuando** se intenta ejecutar `POST` sobre la URL del Worker,
  - **Entonces** el Worker responde `401 Unauthorized`.