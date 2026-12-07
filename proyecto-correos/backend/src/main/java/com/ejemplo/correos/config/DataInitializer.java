package com.ejemplo.correos.config;

import com.ejemplo.correos.entity.Plantilla;
import com.ejemplo.correos.repository.PlantillaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Carga inicial de las plantillas médicas en MySQL si la tabla está vacía.
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner cargarPlantillasIniciales(PlantillaRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new Plantilla(
                                "bienvenida",
                                "Bienvenida de Paciente",
                                "Bienvenido(a) a MediAlerta",
                                "Estimado(a) paciente:\n\n"
                                        + "Le damos la bienvenida a nuestro consultorio. A partir de ahora recibirá por este medio los recordatorios de sus citas y la información importante sobre su atención.\n\n"
                                        + "Si tiene alguna pregunta, no dude en contactarnos.\n\n"
                                        + "Cordialmente,\n"
                                        + "Equipo MediAlerta"
                        ),
                        new Plantilla(
                                "recordatorio",
                                "Recordatorio de Cita Médica",
                                "Recordatorio de su cita médica",
                                "Estimado(a) paciente:\n\n"
                                        + "Le recordamos que tiene una cita médica programada en nuestro consultorio. Por favor llegue 15 minutos antes y traiga su documento de identidad.\n\n"
                                        + "Si no puede asistir, le agradecemos avisarnos con anticipación para reprogramarla.\n\n"
                                        + "Cordialmente,\n"
                                        + "Equipo MediAlerta"
                        ),
                        new Plantilla(
                                "agradecimiento",
                                "Agradecimiento Post-Consulta",
                                "Gracias por su visita",
                                "Estimado(a) paciente:\n\n"
                                        + "Gracias por confiar en nosotros para el cuidado de su salud. Recuerde seguir las indicaciones entregadas durante su consulta.\n\n"
                                        + "Si presenta alguna molestia o duda, comuníquese con el consultorio.\n\n"
                                        + "Cordialmente,\n"
                                        + "Equipo MediAlerta"
                        )
                ));
            }
        };
    }
}
