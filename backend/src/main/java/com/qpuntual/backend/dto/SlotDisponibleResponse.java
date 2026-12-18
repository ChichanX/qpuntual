package com.qpuntual.backend.dto;

import java.time.LocalDateTime;

public record SlotDisponibleResponse(String horaInicio, LocalDateTime fechaHoraInicio, LocalDateTime fechaHoraFin) {
}