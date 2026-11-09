package com.ejemplo.correos.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.Map;

/**
 * Manejo centralizado de errores: convierte excepciones en respuestas JSON
 * limpias para que Angular pueda mostrarlas.
 */
@RestControllerAdvice
public class ManejadorErrores {

    /** Datos inválidos (falló @Valid) -> 400 con el error de cada campo. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errores.put(e.getField(), e.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("ok", false, "errores", errores));
    }

    /** Falló la llamada al Worker (caído, secret incorrecto, SendGrid rechazó) -> 502. */
    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<Map<String, Object>> worker(RestClientException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("ok", false, "error", "No se pudo enviar el correo. Revisa el Worker y SendGrid."));
    }
}
