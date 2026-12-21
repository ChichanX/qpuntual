package com.qpuntual.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ReservaPublicaCreadaResponse(
        UUID citaId,
        String estado,
        String negocioNombre,
        String negocioTelefono,
        String servicioNombre,
        String profesionalNombre,
        LocalDateTime fechaHoraInicio,
        LocalDateTime fechaHoraFin,
        String clienteNombre,
        String nombreAtendido,
        String tokenPublico,
        LocalDateTime expiraEn,
        UUID grupoReservaId) {
}
