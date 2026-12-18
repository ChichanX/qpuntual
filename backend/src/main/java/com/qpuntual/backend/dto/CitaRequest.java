package com.qpuntual.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record CitaRequest(UUID clienteId, UUID profesionalId, UUID servicioId, LocalDateTime fechaHoraInicio,
        String canal) {
}