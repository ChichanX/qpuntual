package com.qpuntual.backend.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record DisponibilidadResponse(UUID profesionalId, UUID servicioId, LocalDate fecha,
        List<SlotDisponibleResponse> slots) {
}