package com.qpuntual.backend.dto;

public record ErrorResponse(int status, String error, String mensaje, String path) {
}