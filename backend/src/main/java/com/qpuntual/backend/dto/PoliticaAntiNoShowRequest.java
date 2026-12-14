package com.qpuntual.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record PoliticaAntiNoShowRequest(
        @Min(0) @Max(100) int puntajeInicial,
        @Min(0) @Max(100) int bonificacionAsistencia,
        @Min(0) @Max(100) int penalizacionNoShow,
        @Min(0) @Max(100) int penalizacionCancelado,
        @Min(0) @Max(100) int umbralConfiable,
        @Min(0) @Max(100) int umbralAceptable,
        @Min(0) @Max(100) int umbralRiesgo,
        @Min(0) @Max(100) int umbralMuyRiesgoso) {
}