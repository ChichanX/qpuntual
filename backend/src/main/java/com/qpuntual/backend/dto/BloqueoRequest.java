package com.qpuntual.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record BloqueoRequest(String tipo, UUID profesionalId, LocalDate fechaInicio, LocalDate fechaFin,
        LocalTime horaInicio, LocalTime horaFin, String motivo, String notas) {
}