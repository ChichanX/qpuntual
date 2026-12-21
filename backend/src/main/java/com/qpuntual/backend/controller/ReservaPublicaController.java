package com.qpuntual.backend.controller;

import com.qpuntual.backend.dto.DisponibilidadResponse;
import com.qpuntual.backend.dto.ReservaPublicaCreadaResponse;
import com.qpuntual.backend.dto.ReservaPublicaEstadoResponse;
import com.qpuntual.backend.dto.ReservaPublicaRequest;
import com.qpuntual.backend.dto.ReservaPublicaResponse;
import com.qpuntual.backend.service.ReservaPublicaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.UUID;

@RestController
@RequestMapping("/api/public/reserva")
public class ReservaPublicaController {

    private final ReservaPublicaService reservaPublicaService;

    public ReservaPublicaController(ReservaPublicaService reservaPublicaService) {
        this.reservaPublicaService = reservaPublicaService;
    }

    @GetMapping("/{slug}")
    public ReservaPublicaResponse obtener(@PathVariable String slug) {
        return reservaPublicaService.obtener(slug);
    }

    @GetMapping("/{slug}/disponibilidad")
    public DisponibilidadResponse disponibilidad(@PathVariable String slug,
            @RequestParam UUID profesionalId,
            @RequestParam UUID servicioId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return reservaPublicaService.disponibilidad(slug, profesionalId, servicioId, fecha);
    }

    @PostMapping("/{slug}/citas")
    public ResponseEntity<ReservaPublicaCreadaResponse> crear(@PathVariable String slug,
            @RequestBody ReservaPublicaRequest request, HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservaPublicaService.crear(slug, request, ipHash(httpRequest)));
    }

    @GetMapping("/estado/{tokenPublico}")
    public ReservaPublicaEstadoResponse estado(@PathVariable String tokenPublico) {
        return reservaPublicaService.obtenerEstado(tokenPublico);
    }

    @PostMapping("/estado/{tokenPublico}/cancelar")
    public ReservaPublicaEstadoResponse cancelar(@PathVariable String tokenPublico) {
        return reservaPublicaService.cancelarPorToken(tokenPublico);
    }

    // Store only a hash of the IP, never the raw address.
    private String ipHash(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        } else {
            ip = ip.split(",")[0].trim();
        }
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(("qpuntual:" + ip).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            return null;
        }
    }
}
