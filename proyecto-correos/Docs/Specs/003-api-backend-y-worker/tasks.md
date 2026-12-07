# Tasks 003: API e Integración

## Fase 1 — Código
- [x] **T001** Agregar el handler `@ExceptionHandler(Exception.class)` en `backend/src/main/java/com/ejemplo/correos/exception/ManejadorErrores.java`.
- [x] **T002** Ejecutar `mvn clean package` sin errores.

## Fase 2 — Preparación local
- [x] **T003** [MANUAL] Crear `worker/.dev.vars` a partir de `.dev.vars.example` con los valores reales.
- [x] **T004** [MANUAL] Levantar el Worker con `npx wrangler dev`.
- [x] **T005** [MANUAL] Levantar el backend con `SPRING_DATASOURCE_PASSWORD` y `WORKER_SECRET`.

## Fase 3 — Verificación
- [x] **T006** [MANUAL] Envío válido → `200` y el correo llega.
- [x] **T007** [MANUAL] Envío con `"to": "correo-malo"` → `400` con `errores.to`.
- [x] **T008** [MANUAL] Backend con `WORKER_SECRET` distinto → `502`.
- [x] **T009** [MANUAL] Worker apagado → `502`.