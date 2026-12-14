package com.qpuntual.backend.dto;

import java.util.UUID;

public record ClienteResponse(
        UUID id,
        String nombre,
        String telefono,
        String email,
        String notas,
        boolean activo,
        int totalCitas,
        int citasCompletadas,
        int citasNoShow,
        int citasCanceladas,
        int puntaje,
        String nivel,
        String accionRecomendada) {
}