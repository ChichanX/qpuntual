package com.qpuntual.backend.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ServicioPublicoResponse(
        UUID id,
        String nombre,
        String descripcion,
        int duracionMinutos,
        BigDecimal precio) {
}