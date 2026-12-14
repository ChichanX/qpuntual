package com.qpuntual.backend.dto;

import java.math.BigDecimal;

public record ServicioRequest(
        String nombre,
        String descripcion,
        Integer duracionMinutos,
        BigDecimal precio) {
}