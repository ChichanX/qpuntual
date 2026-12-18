package com.qpuntual.backend.dto;

import java.time.LocalTime;

public record HorarioDiaRequest(int diaSemana, boolean activo, LocalTime horaInicio, LocalTime horaFin,
        LocalTime horaInicioAlmuerzo, LocalTime horaFinAlmuerzo, Integer intervaloMinutos) {
}