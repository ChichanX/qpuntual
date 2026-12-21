package com.qpuntual.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ReservaPublicaRequest(
        UUID servicioId,
        UUID profesionalId,
        LocalDateTime fechaHoraInicio,
        String clienteNombre,
        String clienteTelefono,
        String nombreAtendido,
        String claveIdempotencia,
        UUID grupoReservaId) {
}
