package com.ejemplo.correos.service;

import com.ejemplo.correos.dto.PlantillaDto;
import com.ejemplo.correos.entity.Plantilla;
import com.ejemplo.correos.repository.PlantillaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Capa de servicio: consulta las plantillas médicas almacenadas en MySQL.
 */
@Service
public class PlantillaService {

    private final PlantillaRepository repository;

    public PlantillaService(PlantillaRepository repository) {
        this.repository = repository;
    }

    public List<PlantillaDto> listar() {
        return repository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public Optional<PlantillaDto> buscarPorId(String id) {
        return repository.findById(id)
                .map(this::toDto);
    }

    private PlantillaDto toDto(Plantilla plantilla) {
        return new PlantillaDto(
                plantilla.getId(),
                plantilla.getNombre(),
                plantilla.getSubject(),
                plantilla.getMessage()
        );
    }
}
