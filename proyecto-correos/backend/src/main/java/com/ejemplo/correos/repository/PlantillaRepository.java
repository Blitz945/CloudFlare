package com.ejemplo.correos.repository;

import com.ejemplo.correos.entity.Plantilla;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA para consultar las plantillas médicas almacenadas en MySQL.
 */
public interface PlantillaRepository extends JpaRepository<Plantilla, String> {
}
