package com.ejemplo.correos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada. @SpringBootApplication activa:
 *  - el escaneo de componentes (encuentra controladores, servicios, config),
 *  - la autoconfiguración (Tomcat, JSON, validación...).
 */
@SpringBootApplication
public class CorreosApplication {
    public static void main(String[] args) {
        SpringApplication.run(CorreosApplication.class, args);
    }
}
