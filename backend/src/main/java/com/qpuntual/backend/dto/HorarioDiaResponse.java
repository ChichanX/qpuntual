package com.qpuntual.backend.dto;

import java.time.LocalTime;

public record HorarioDiaResponse(int diaSemana, boolean activo, LocalTime horaInicio, LocalTime horaFin,
        LocalTime horaInicioAlmuerzo, LocalTime horaFinAlmuerzo, int intervaloMinutos) {
}