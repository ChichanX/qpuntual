package com.qpuntual.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record CitaResponse(UUID id, UUID clienteId, String clienteNombre, String clienteTelefono,
        int clientePuntaje, UUID profesionalId, String profesionalNombre, UUID servicioId, String servicioNombre,
        LocalDateTime fechaHoraInicio, LocalDateTime fechaHoraFin, String estado, String canal,
        String motivoCancelacion, String nombreAtendido, LocalDateTime expiraEn, LocalDateTime confirmadaEn,
        LocalDateTime recordatorioAbiertoEn, UUID grupoReservaId) {
}
