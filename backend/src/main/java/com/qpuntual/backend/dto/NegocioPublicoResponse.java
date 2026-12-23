package com.qpuntual.backend.dto;

public record NegocioPublicoResponse(
        String nombreNegocio,
        String slug,
        String telefono,
        String logoUrl) {
}
