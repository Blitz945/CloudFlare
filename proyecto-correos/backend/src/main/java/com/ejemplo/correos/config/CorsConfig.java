package com.ejemplo.correos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS: el navegador bloquea que Angular (localhost:4200) llame a un servidor
 * de otro origen (localhost:8080) salvo que ese servidor lo autorice.
 * Aquí autorizamos solo el origen de Angular, solo para rutas /api/**.
 */
@Configuration
public class CorsConfig {

    @Value("${cors.allowed-origin}")
    private String origenPermitido;

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins(origenPermitido)
                        .allowedMethods("GET", "POST");
            }
        };
    }
}
