package com.qpuntual.backend.dto;

public record AuthResponse(
        String token,
        String tenantId,
        String nombre,
        String email,
        String rol,
        String nombreNegocio) {
}