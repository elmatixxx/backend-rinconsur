package cl.duocuc.rinconsur.backend.dto;

import jakarta.validation.constraints.NotBlank;

/** Cuerpo de POST /api/usuarios/login -> { "email": "...", "password": "..." } */
public record LoginRequest(
        @NotBlank(message = "El email es obligatorio") String email,
        @NotBlank(message = "La contraseña es obligatoria") String password
) {}
