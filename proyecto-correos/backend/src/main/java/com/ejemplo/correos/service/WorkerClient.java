package com.ejemplo.correos.service;

import com.ejemplo.correos.dto.EmailRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Cliente HTTP hacia el Cloudflare Worker.
 * Spring Boot NO habla con SendGrid: solo con el Worker.
 *
 * Seguridad: cada petición lleva la cabecera X-Api-Secret con la contraseña
 * compartida. El Worker la compara con su propio secret WORKER_SECRET.
 */
@Service
public class WorkerClient {

    private final RestClient restClient;
    private final String workerSecret;

    public WorkerClient(
            @Value("${worker.url}") String workerUrl,
            // >>> Se lee worker.secret de application.properties / variable WORKER_SECRET <<<
            @Value("${worker.secret}") String workerSecret) {
        this.restClient = RestClient.builder().baseUrl(workerUrl).build();
        this.workerSecret = workerSecret;
    }

    /**
     * Envía el correo al Worker. Si el Worker responde con error (401, 502...),
     * RestClient lanza RestClientResponseException, que gestiona el
     * ManejadorErrores global.
     */
    public void enviar(EmailRequest correo) {
        restClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Api-Secret", workerSecret)
                .body(correo)          // se convierte a JSON automáticamente
                .retrieve()
                .toBodilessEntity();   // no necesitamos el cuerpo de la respuesta
    }
}
