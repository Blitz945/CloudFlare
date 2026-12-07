# Plan 003: Contratos e Integración

## Estado Actual

- `EmailController`, `PlantillaController`, `WorkerClient`, `EmailRequest` y `CorsConfig` ya cumplen el contrato.
- `ManejadorErrores` maneja validación (400) y `RestClientException` (502), pero no errores inesperados.
- `worker/src/index.js` ya valida el secreto, el método y los campos, y llama a SendGrid.

## Archivo Afectado

| Acción | Archivo |
| :--- | :--- |
| Modificar | `backend/src/main/java/com/ejemplo/correos/exception/ManejadorErrores.java` |

## Detalle Técnico

Agregar un tercer handler en `ManejadorErrores` que preserve los códigos HTTP propios de Spring MVC:
```java
@ExceptionHandler(Exception.class)
public ResponseEntity<Map<String, Object>> general(Exception ex) {
    if (ex instanceof ErrorResponse err) {
        String motivo = err.getBody().getDetail();
        if (motivo == null || motivo.isBlank()) {
            motivo = err.getBody().getTitle();
        }
        if (motivo == null || motivo.isBlank()) {
            motivo = "Error en la solicitud.";
        }
        return ResponseEntity.status(err.getStatusCode())
                .body(Map.of("ok", false, "error", motivo));
    }
    if (ex instanceof HttpMessageNotReadableException) {
        return ResponseEntity.badRequest()
                .body(Map.of("ok", false, "error", "El cuerpo de la petición no es un JSON válido."));
    }
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("ok", false, "error", "Ocurrió un error interno en el servidor."));
}
```
Los handlers existentes no cambian (Spring usa siempre el más específico: `MethodArgumentNotValidException` → `400` con `errores`, y `RestClientException` → `502`). Con este handler genérico:
- Las excepciones que implementan `ErrorResponse` (`404` de ruta inexistente, `405` método no permitido, etc.) conservan su código HTTP y devuelven `{"ok": false, "error": "<motivo breve>"}`.
- `HttpMessageNotReadableException` devuelve `400` con `{"ok": false, "error": "El cuerpo de la petición no es un JSON válido."}`.
- Cualquier otra excepción inesperada devuelve `500` con `{"ok": false, "error": "Ocurrió un error interno en el servidor."}`.

## No Modificar

`EmailController.java`, `PlantillaController.java`, `WorkerClient.java`, `EmailRequest.java`, `CorsConfig.java`, `worker/src/index.js`, `worker/wrangler.toml`.

## Prueba Local del Flujo Completo

**Terminal 1 — Worker** (desde `worker/`):
```powershell
npm install
copy .dev.vars.example .dev.vars   # editar con API key, FROM_EMAIL y WORKER_SECRET reales
npx wrangler dev                    # http://localhost:8787
```

**Terminal 2 — Backend** (desde `backend/`):
```powershell
$env:SPRING_DATASOURCE_PASSWORD="tu_clave_de_root"
$env:WORKER_SECRET="el_mismo_valor_de_.dev.vars"
mvn spring-boot:run
```

**Terminal 3 — Prueba:**
```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/emails/send -ContentType "application/json" -Body '{"to":"tu_correo@gmail.com","subject":"Prueba MediAlerta","message":"Correo de prueba"}'
```