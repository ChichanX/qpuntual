package com.qpuntual.backend.dto;

import java.util.UUID;

public record ProfesionalPublicoResponse(
        UUID id,
        String nombre,
        String especialidad,
        String fotoUrl) {
}