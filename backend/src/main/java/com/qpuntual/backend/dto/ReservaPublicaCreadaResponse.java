package com.qpuntual.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ReservaPublicaCreadaResponse(
        UUID citaId,
        String estado,
        String negocioNombre,
        String servicioNombre,
        String profesionalNombre,
        LocalDateTime fechaHoraInicio,
        LocalDateTime fechaHoraFin,
        String clienteNombre) {
}