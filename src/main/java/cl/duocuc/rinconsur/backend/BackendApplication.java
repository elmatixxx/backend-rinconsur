package cl.duocuc.rinconsur.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del backend.
 * Arquitectura por capas: controller -> service -> repository -> model (+ exception).
 * Desde el emulador Android la URL base es http://10.0.2.2:8080/
 */
@SpringBootApplication
public class BackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }
}
