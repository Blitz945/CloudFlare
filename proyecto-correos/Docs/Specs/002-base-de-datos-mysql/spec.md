# Spec 002: Persistencia de Plantillas en MySQL

- **Estado:** Aprobado
- **Depende de:** Spec 001
- **Alcance:** Solo `backend/`

## Propósito

Las plantillas médicas deben guardarse en MySQL en lugar de estar en memoria, para que el consultorio tenga una fuente de datos real y persistente.

## Historia de Usuario

### HU-04 — Plantillas disponibles desde la base de datos (Prioridad P1)
Como asistente, quiero que las plantillas médicas estén siempre disponibles al abrir la aplicación, incluso después de reiniciar el sistema.

- **Dado** MySQL activo, **cuando** arranca el backend, **entonces** la tabla `plantillas` existe con las 3 plantillas médicas.
- **Dado** que el backend se reinicia, **cuando** vuelve a arrancar, **entonces** las plantillas no se duplican.

## Requisitos Funcionales

- **RF-02.1** Las plantillas se almacenan en la tabla `plantillas` de MySQL.
- **RF-02.2** Si la tabla está vacía al arrancar, se insertan automáticamente las 3 plantillas médicas.
- **RF-02.3** Los endpoints `GET /api/plantillas` y `GET /api/plantillas/{id}` leen desde MySQL sin cambiar su contrato.
- **RF-02.4** La contraseña de MySQL nunca se escribe en el código; se lee de una variable de entorno.

## Entidad: Plantilla

| Campo | Tipo MySQL | Restricción |
| :--- | :--- | :--- |
| `id` | `VARCHAR(50)` | `PRIMARY KEY` |
| `nombre` | `VARCHAR(100)` | `NOT NULL` |
| `subject` | `VARCHAR(200)` | `NOT NULL` |
| `message` | `TEXT` | `NOT NULL` |

## Contenido de las Plantillas

**1. `bienvenida` — Bienvenida de Paciente**
- Asunto: `Bienvenido(a) a MediAlerta`
- Mensaje:
  ```text
  Estimado(a) paciente:

  Le damos la bienvenida a nuestro consultorio. A partir de ahora recibirá por este medio los recordatorios de sus citas y la información importante sobre su atención.

  Si tiene alguna pregunta, no dude en contactarnos.

  Cordialmente,
  Equipo MediAlerta
  ```

**2. `recordatorio` — Recordatorio de Cita Médica**
- Asunto: `Recordatorio de su cita médica`
- Mensaje:
  ```text
  Estimado(a) paciente:

  Le recordamos que tiene una cita médica programada en nuestro consultorio. Por favor llegue 15 minutos antes y traiga su documento de identidad.

  Si no puede asistir, le agradecemos avisarnos con anticipación para reprogramarla.

  Cordialmente,
  Equipo MediAlerta
  ```

**3. `agradecimiento` — Agradecimiento Post-Consulta**
- Asunto: `Gracias por su visita`
- Mensaje:
  ```text
  Estimado(a) paciente:

  Gracias por confiar en nosotros para el cuidado de su salud. Recuerde seguir las indicaciones entregadas durante su consulta.

  Si presenta alguna molestia o duda, comuníquese con el consultorio.

  Cordialmente,
  Equipo MediAlerta
  ```

## Criterios de Aceptación

1. En Workbench, `SELECT * FROM correos_db.plantillas;` devuelve 3 registros.
2. `curl.exe http://localhost:8080/api/plantillas` → `200 OK` con las 3 plantillas médicas.
3. `curl.exe -i http://localhost:8080/api/plantillas/noexiste` → `404 Not Found`.
4. Tras reiniciar el backend siguen siendo 3 registros.
5. `mvn clean package` compila sin errores.