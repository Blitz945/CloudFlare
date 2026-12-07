package com.ejemplo.correos.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad JPA mapeada a la tabla {@code plantillas} en MySQL.
 */
@Entity
@Table(name = "plantillas")
public class Plantilla {

    @Id
    @Column(length = 50)
    private String id;

    @Column(length = 100, nullable = false)
    private String nombre;

    @Column(length = 200, nullable = false)
    private String subject;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    protected Plantilla() {
    }

    public Plantilla(String id, String nombre, String subject, String message) {
        this.id = id;
        this.nombre = nombre;
        this.subject = subject;
        this.message = message;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getSubject() {
        return subject;
    }

    public String getMessage() {
        return message;
    }
}
