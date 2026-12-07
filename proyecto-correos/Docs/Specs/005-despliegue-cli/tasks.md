# Tasks 005: Despliegue

## Fase 1 — Archivos (agente)
- [x] **T001** Mover `proyecto-correos/Dockerfile` a `backend/Dockerfile` y reescribirlo según el plan.
- [x] **T002** Mover `proyecto-correos/.dockerignore` a `backend/.dockerignore`.
- [x] **T003** [P] Crear `frontend/Dockerfile`.
- [x] **T004** [P] Crear `frontend/nginx.conf.template`.
- [x] **T005** [P] Crear `frontend/.dockerignore`.
- [x] **T006** [P] Crear `proyecto-correos/.gitignore`.

## Fase 2 — Worker
- [ ] **T007** [MANUAL] `wrangler login`, cargar los 3 secretos y `wrangler deploy`. Anotar la URL.

## Fase 3 — Railway
- [ ] **T008** [MANUAL] `railway login`, `railway init` y `railway add --database mysql`.
- [ ] **T009** [MANUAL] Crear los servicios `backend` y `frontend` y generar sus dominios. Anotar ambas URLs.
- [ ] **T010** [MANUAL] Configurar las 6 variables del backend.
- [ ] **T011** [MANUAL] `railway up --service backend` desde `backend/`.
- [ ] **T012** Reemplazar `apiUrl` en `frontend/src/environments/environment.ts` con la URL real del backend.
- [ ] **T013** [MANUAL] `railway up --service frontend` desde `frontend/`.

## Fase 4 — Verificación y cierre
- [ ] **T014** [MANUAL] Ejecutar las 3 pruebas de humo de la spec.
- [ ] **T015** Reemplazar las URLs `<pendiente>` del `README.md` por las reales.

`[P]` = tareas que pueden hacerse en paralelo.