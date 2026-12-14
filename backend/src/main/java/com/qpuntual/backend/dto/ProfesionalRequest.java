package com.qpuntual.backend.dto;

public record ProfesionalRequest(
        String nombre,
        String especialidad,
        String telefono,
        String fotoUrl) {
}