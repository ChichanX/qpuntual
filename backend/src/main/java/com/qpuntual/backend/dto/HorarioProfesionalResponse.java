package com.qpuntual.backend.dto;

import java.util.List;
import java.util.UUID;

public record HorarioProfesionalResponse(UUID profesionalId, List<HorarioDiaResponse> dias) {
}