# Tasks 002: MySQL + JPA

## Fase 1 — Configuración
- [x] **T001** Agregar `spring-boot-starter-data-jpa` y `mysql-connector-j` en `backend/pom.xml`.
- [x] **T002** Reemplazar todo el contenido de `backend/src/main/resources/application.properties` por el del plan (elimina la línea rota).

## Fase 2 — Persistencia
- [x] **T003** Crear `backend/src/main/java/com/ejemplo/correos/entity/Plantilla.java`.
- [x] **T004** Crear `backend/src/main/java/com/ejemplo/correos/repository/PlantillaRepository.java`.
- [x] **T005** Crear `backend/src/main/java/com/ejemplo/correos/config/DataInitializer.java` con las 3 plantillas de la spec.
- [x] **T006** Modificar `backend/src/main/java/com/ejemplo/correos/service/PlantillaService.java` para usar el repositorio.

## Fase 3 — Verificación
- [x] **T007** Ejecutar `mvn clean package` sin errores.
- [x] **T008** [MANUAL] Arrancar el backend con `SPRING_DATASOURCE_PASSWORD` y revisar en Workbench que `correos_db.plantillas` tenga 3 registros.
- [x] **T009** [MANUAL] Probar `curl.exe http://localhost:8080/api/plantillas` (200) y `/api/plantillas/noexiste` (404).
- [x] **T010** [MANUAL] Reiniciar el backend y confirmar que siguen siendo 3 registros.