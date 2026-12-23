package com.qpuntual.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ReservaPublicaEstadoResponse(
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
        LocalDateTime expiraEn,
        boolean puedeCancelar,
        String negocioSlug,
        String clienteTelefono,
        String negocioLogoUrl) {
}
