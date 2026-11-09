package com.ejemplo.correos.dto;

/** Una plantilla de correo: asunto y mensaje predefinidos. */
public record PlantillaDto(String id, String nombre, String subject, String message) {}
