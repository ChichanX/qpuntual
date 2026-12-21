package com.qpuntual.backend.controller;

import com.qpuntual.backend.dto.*;
import com.qpuntual.backend.service.CitaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/citas")
@CrossOrigin(origins = "http://localhost:4200")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @GetMapping("/disponibilidad")
    public DisponibilidadResponse disponibilidad(@RequestParam UUID profesionalId, @RequestParam UUID servicioId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return citaService.disponibilidad(profesionalId, servicioId, fecha);
    }

    @PostMapping
    public ResponseEntity<CitaResponse> crear(@RequestBody CitaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(citaService.crear(request));
    }

    @GetMapping
    public List<CitaResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) UUID profesionalId) {
        return citaService.listar(fecha, profesionalId);
    }

    @GetMapping("/{id}")
    public CitaResponse obtener(@PathVariable UUID id) {
        return citaService.obtener(id);
    }

    @PostMapping("/{id}/cancelar")
    public CitaResponse cancelar(@PathVariable UUID id, @RequestBody(required = false) CancelarCitaRequest request) {
        return citaService.cancelar(id, request);
    }

    @PostMapping("/{id}/reprogramar")
    public CitaResponse reprogramar(@PathVariable UUID id, @RequestBody ReprogramarCitaRequest request) {
        return citaService.reprogramar(id, request);
    }

    @PostMapping("/{id}/completar")
    public CitaResponse completar(@PathVariable UUID id) {
        return citaService.completar(id);
    }

    @PostMapping("/{id}/no-show")
    public CitaResponse noShow(@PathVariable UUID id) {
        return citaService.noShow(id);
    }

    @PostMapping("/{id}/confirmar")
    public ResponseEntity<CitaResponse> confirmar(@PathVariable UUID id) {
        return ResponseEntity.ok(citaService.confirmar(id));
    }

    @PostMapping("/grupo/{grupoReservaId}/confirmar")
    public List<CitaResponse> confirmarGrupo(@PathVariable UUID grupoReservaId) {
        return citaService.confirmarGrupo(grupoReservaId);
    }

    @PostMapping("/{id}/rechazar")
    public CitaResponse rechazar(@PathVariable UUID id,
            @RequestBody(required = false) CancelarCitaRequest request) {
        return citaService.rechazar(id, request);
    }

    @PostMapping("/{id}/recordatorio-abierto")
    public CitaResponse recordatorioAbierto(@PathVariable UUID id) {
        return citaService.marcarRecordatorioAbierto(id);
    }
}
