package com.ejemplo.correos.controller;

import com.ejemplo.correos.dto.EmailRequest;
import com.ejemplo.correos.service.WorkerClient;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * CONTROLADOR 1: envío de correos.
 * Endpoint:  POST http://localhost:8080/api/emails/send
 */
@RestController                 // clase que responde peticiones HTTP con JSON
@RequestMapping("/api/emails")  // prefijo común de las rutas
public class EmailController {

    private final WorkerClient workerClient;

    // Inyección de dependencias por constructor: Spring entrega el WorkerClient.
    public EmailController(WorkerClient workerClient) {
        this.workerClient = workerClient;
    }

    /**
     * @Valid  -> aplica las reglas del DTO (@Email, @NotBlank...). Si fallan,
     *            el método ni se ejecuta y se responde 400.
     * @RequestBody -> convierte el JSON entrante en un EmailRequest.
     */
    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> enviar(@Valid @RequestBody EmailRequest request) {
        workerClient.enviar(request); // reenvía al Worker
        return ResponseEntity.ok(Map.of("ok", true, "mensaje", "Correo enviado correctamente"));
    }
}
