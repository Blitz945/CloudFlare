package com.ejemplo.correos.service;

import com.ejemplo.correos.dto.PlantillaDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Capa de servicio: contiene la lógica, para que el controlador solo
 * reciba/devuelva datos. Las plantillas están en memoria para simplificar;
 * en un proyecto real vendrían de una base de datos.
 */
@Service
public class PlantillaService {

    private final List<PlantillaDto> plantillas = List.of(
            new PlantillaDto("bienvenida", "Bienvenida",
                    "¡Bienvenido!", "Hola, gracias por registrarte. Estamos felices de tenerte con nosotros."),
            new PlantillaDto("recordatorio", "Recordatorio",
                    "Recordatorio importante", "Hola, te recordamos que tienes una tarea pendiente."),
            new PlantillaDto("agradecimiento", "Agradecimiento",
                    "Gracias", "Muchas gracias por tu tiempo y tu apoyo.")
    );

    public List<PlantillaDto> listar() {
        return plantillas;
    }

    public Optional<PlantillaDto> buscarPorId(String id) {
        return plantillas.stream().filter(p -> p.id().equals(id)).findFirst();
    }
}
