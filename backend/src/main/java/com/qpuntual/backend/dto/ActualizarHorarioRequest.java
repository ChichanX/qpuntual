package com.qpuntual.backend.dto;

import java.util.List;

public record ActualizarHorarioRequest(List<HorarioDiaRequest> dias) {
}
