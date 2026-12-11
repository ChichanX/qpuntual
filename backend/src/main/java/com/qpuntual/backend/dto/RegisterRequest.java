package com.qpuntual.backend.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank String nombreNegocio,
        @NotBlank @Pattern(regexp = "^[a-z0-9-]+$", message = "El slug solo puede tener letras minusculas, numeros y guion") String slug,
        @NotBlank String nombreAdmin,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, message = "La clave debe tener minimo 8 caracteres") String password,
        String telefono) {
}