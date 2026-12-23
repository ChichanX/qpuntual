package com.qpuntual.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PanelHoyResponse(
        LocalDate fecha,
        String negocioNombre,
        String negocioLogoUrl,
        String plantillaRecordatorio,
        String plantillaConfirmacion,
        Resumen resumen,
        List<CitaPanel> pendientes,
        List<CitaPanel> citasHoy,
        List<CitaPanel> citasManana) {

    public record Resumen(
            int pendientesConfirmar,
            int citasHoy,
            int confirmadasHoy,
            int pendientesHoy,
            int recordatoriosPendientesHoy,
            UUID proximaCitaId,
            LocalDateTime proximaCitaInicio) {
    }

    public record CitaPanel(
            UUID id,
            UUID clienteId,
            String clienteNombre,
            String clienteTelefono,
            int clientePuntaje,
            String nombreAtendido,
            UUID profesionalId,
            String profesionalNombre,
            UUID servicioId,
            String servicioNombre,
            LocalDateTime fechaHoraInicio,
            LocalDateTime fechaHoraFin,
            String estado,
            String canal,
            LocalDateTime expiraEn,
            LocalDateTime confirmadaEn,
            LocalDateTime recordatorioAbiertoEn,
            UUID grupoReservaId,
            String tokenPublico) {
    }
}
