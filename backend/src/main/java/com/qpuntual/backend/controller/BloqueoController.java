package com.qpuntual.backend.controller;

import com.qpuntual.backend.dto.BloqueoRequest;
import com.qpuntual.backend.dto.BloqueoResponse;
import com.qpuntual.backend.service.BloqueoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bloqueos")
@CrossOrigin(origins = "http://localhost:4200")
public class BloqueoController {

    private final BloqueoService bloqueoService;

    public BloqueoController(BloqueoService bloqueoService) {
        this.bloqueoService = bloqueoService;
    }

    @PostMapping
    public ResponseEntity<BloqueoResponse> crear(@RequestBody BloqueoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bloqueoService.crear(request));
    }

    @GetMapping
    public List<BloqueoResponse> listar() {
        return bloqueoService.listar();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        bloqueoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}