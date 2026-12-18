package com.qpuntual.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record BloqueoResponse(UUID id, String tipo, UUID profesionalId, String profesionalNombre, LocalDate fechaInicio,
        LocalDate fechaFin, LocalTime horaInicio, LocalTime horaFin, String motivo, String notas) {
}