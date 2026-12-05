package com.eoi.notas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Punto de entrada que configura y arranca la aplicación Spring Boot. */
@SpringBootApplication
public class GestionNotasApplication {

    /** Inicia el contexto de Spring y el servidor web integrado. */
    public static void main(String[] args) {
        SpringApplication.run(GestionNotasApplication.class, args);
    }
}
