# Plan 002: Implementación de MySQL + JPA

## Contexto Técnico

- Spring Boot 3.3.5, Java 17, Spring Data JPA, Hibernate (`ddl-auto=update`), driver `mysql-connector-j`.
- Ruta base del código: `backend/src/main/java/com/ejemplo/correos/`

## Estado Actual

- `pom.xml` solo tiene `spring-boot-starter-web` y `spring-boot-starter-validation`.
- `PlantillaService.java` guarda 3 plantillas genéricas en una lista en memoria.
- `application.properties` tiene al final una línea rota que empieza por `cloudflare.worker.url=` y termina en `.\mvnw.cmd spring-boot:run`.

## Archivos Afectados

| Acción | Archivo |
| :--- | :--- |
| Modificar | `backend/pom.xml` |
| Reemplazar | `backend/src/main/resources/application.properties` |
| Crear | `entity/Plantilla.java` |
| Crear | `repository/PlantillaRepository.java` |
| Crear | `config/DataInitializer.java` |
| Modificar | `service/PlantillaService.java` |

## Detalle Técnico

### `pom.xml`
Agregar `spring-boot-starter-data-jpa` y `com.mysql:mysql-connector-j` (`<scope>runtime</scope>`). Mantener `<java.version>17</java.version>`.

### `application.properties` (contenido completo)
```properties
server.port=${PORT:8080}

spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3306/correos_db?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:root}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false

worker.url=${WORKER_URL:http://localhost:8787}
worker.secret=${WORKER_SECRET:cambia_esta_cadena}

cors.allowed-origin=${CORS_ALLOWED_ORIGIN:http://localhost:4200}
```

### `entity/Plantilla.java`
- `@Entity`, `@Table(name = "plantillas")`.
- Campos con `@Column` según la tabla de la spec (`message` con `columnDefinition = "TEXT"`).
- Constructor vacío `protected`, constructor con los 4 campos y getters. Sin setters.

### `repository/PlantillaRepository.java`
`public interface PlantillaRepository extends JpaRepository<Plantilla, String> {}`

### `config/DataInitializer.java`
- `@Configuration` con un `@Bean CommandLineRunner`.
- Si `repository.count() == 0`, `saveAll` con las 3 plantillas de la spec (saltos de línea como `\n`).

### `service/PlantillaService.java`
- Quitar la lista en memoria; inyectar `PlantillaRepository` por constructor.
- `listar()` → `findAll()` mapeado a `PlantillaDto`.
- `buscarPorId(String id)` → `findById(id)` mapeado a `PlantillaDto`.
- **Mantener las firmas**: `List<PlantillaDto> listar()` y `Optional<PlantillaDto> buscarPorId(String id)`.

## No Modificar

Controladores, DTOs, `WorkerClient.java`, `CorsConfig.java`, `ManejadorErrores.java` y nada fuera de `backend/`.

## Ejecución Local (PowerShell, desde `backend/`)

```powershell
$env:SPRING_DATASOURCE_PASSWORD="tu_clave_de_root"
mvn spring-boot:run
```