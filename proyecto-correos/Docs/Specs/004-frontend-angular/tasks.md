# Tasks 004: Frontend MediAlerta

## Fase 1 — Entornos
- [x] **T001** Crear `frontend/src/environments/environment.ts` y `environment.development.ts`.
- [x] **T002** Agregar `fileReplacements` en la configuración `development` de `frontend/angular.json`.
- [x] **T003** Usar `environment.apiUrl` en `frontend/src/app/services/email.service.ts`.

## Fase 2 — Interfaz
- [x] **T004** Cambiar el `<title>` en `frontend/src/index.html`.
- [x] **T005** Aplicar los textos de la spec en `frontend/src/app/app.component.ts`.
- [x] **T006** Limpiar asunto y mensaje con *-- Redacción libre --* en `aplicarPlantilla()`.
- [x] **T007** Borrar solo el destinatario tras éxito en `enviar()`.
- [x] **T008** Implementar `detalles` y los mensajes de error en `enviar()` y `ngOnInit()`.
- [x] **T009** Mover estilos a `styles` del componente y aplicar el estilo azul; actualizar `frontend/src/styles.css`.

## Fase 3 — Verificación
- [x] **T010** Ejecutar `npm run build` sin errores.
- [x] **T011** [MANUAL] Con el backend local activo, ejecutar `npm start` y verificar los criterios 1 a 4 de la spec.