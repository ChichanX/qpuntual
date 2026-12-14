package com.qpuntual.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record RegistrarEventoRequest(
        @NotBlank(message = "El tipo es obligatorio: ASISTIO, NO_SHOW o CANCELADO") String tipo) {
}