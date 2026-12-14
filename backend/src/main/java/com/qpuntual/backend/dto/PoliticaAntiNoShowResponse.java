package com.qpuntual.backend.dto;

import java.util.UUID;

public record PoliticaAntiNoShowResponse(
                UUID id,
                int puntajeInicial,
                int bonificacionAsistencia,
                int penalizacionNoShow,
                int penalizacionCancelado,
                int umbralConfiable,
                int umbralAceptable,
                int umbralRiesgo,
                int umbralMuyRiesgoso) {
}