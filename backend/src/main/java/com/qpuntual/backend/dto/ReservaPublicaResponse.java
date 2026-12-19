package com.qpuntual.backend.dto;

import java.util.List;

public record ReservaPublicaResponse(
        NegocioPublicoResponse negocio,
        List<ServicioPublicoResponse> servicios,
        List<ProfesionalPublicoResponse> profesionales) {
}