package com.ejemplo.correos.controller;

import com.ejemplo.correos.dto.PlantillaDto;
import com.ejemplo.correos.service.PlantillaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CONTROLADOR 2: plantillas de correo.
 * Endpoints:
 *   GET /api/plantillas        -> lista todas
 *   GET /api/plantillas/{id}   -> devuelve una (404 si no existe)
 * Angular las usa para rellenar el formulario con un clic.
 */
@RestController
@RequestMapping("/api/plantillas")
public class PlantillaController {

    private final PlantillaService servicio;

    public PlantillaController(PlantillaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<PlantillaDto> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlantillaDto> obtener(@PathVariable String id) {
        return servicio.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
