package com.ejemplo.correos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO (Data Transfer Object): representa el JSON que envía Angular:
 *   { "to": "...", "subject": "...", "message": "..." }
 * Las anotaciones definen las reglas; se comprueban gracias a @Valid
 * en el controlador. Si alguna falla, Spring responde 400 automáticamente.
 *
 * Es un "record" de Java 17: clase inmutable con getters automáticos
 * (to(), subject(), message()), y Jackson la serializa a JSON sin más.
 */
public record EmailRequest(
        @NotBlank(message = "El destinatario es obligatorio")
        @Email(message = "El destinatario no es un correo válido")
        String to,

        @NotBlank(message = "El asunto es obligatorio")
        @Size(max = 200, message = "El asunto no puede superar 200 caracteres")
        String subject,

        @NotBlank(message = "El mensaje es obligatorio")
        @Size(max = 5000, message = "El mensaje no puede superar 5000 caracteres")
        String message
) {}
