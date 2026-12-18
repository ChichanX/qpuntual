package com.qpuntual.backend.config;

import com.qpuntual.backend.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> manejarResponseStatus(ResponseStatusException e, HttpServletRequest request) {
        int status = e.getStatusCode().value();
        String mensaje = e.getReason() != null ? e.getReason() : "Error en la solicitud";
        return build(status, mensaje, request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> manejarRutaNoEncontrada(NoResourceFoundException e,
            HttpServletRequest request) {
        return build(404, "Ruta no encontrada. Revisa la URL y que lleve el ID completo", request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> manejarMetodoNoPermitido(HttpRequestMethodNotSupportedException e,
            HttpServletRequest request) {
        return build(405, "Metodo no permitido para esta ruta. Revisa si es GET, POST, PUT o DELETE", request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> manejarParametroFaltante(MissingServletRequestParameterException e,
            HttpServletRequest request) {
        return build(400, "Falta el parametro obligatorio: " + e.getParameterName(), request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> manejarParametroMalFormado(MethodArgumentTypeMismatchException e,
            HttpServletRequest request) {
        return build(400, "Parametro mal formado: " + e.getName() + ". Revisa que el ID este completo", request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarJsonMalFormado(HttpMessageNotReadableException e,
            HttpServletRequest request) {
        return build(400, "JSON o fecha mal formada. Ejemplo de fecha y hora: 2026-12-21T09:00:00", request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> manejarSinPermiso(AccessDeniedException e, HttpServletRequest request) {
        return build(403, "No tienes permiso para hacer esto", request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> manejarTokenInvalido(AuthenticationException e, HttpServletRequest request) {
        return build(401, "Token invalido o vencido. Vuelve a iniciar sesion", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarErrorInterno(Exception e, HttpServletRequest request) {
        log.error("Error no controlado en {}", request.getRequestURI(), e);
        return build(500, "Error interno del servidor. Revisa la consola del backend", request);
    }

    private ResponseEntity<ErrorResponse> build(int status, String mensaje, HttpServletRequest request) {
        String error;
        try {
            error = HttpStatus.valueOf(status).name();
        } catch (IllegalArgumentException e) {
            error = "ERROR";
        }
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status, error, mensaje, request.getRequestURI()));
    }
}