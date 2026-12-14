package com.qpuntual.backend.controller;

import com.qpuntual.backend.dto.ProfesionalRequest;
import com.qpuntual.backend.entity.Profesional;
import com.qpuntual.backend.service.ProfesionalService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/profesionales")
public class ProfesionalController {

    private final ProfesionalService service;

    public ProfesionalController(ProfesionalService service) {
        this.service = service;
    }

    @GetMapping
    public List<Profesional> listar() {
        return service.listar();
    }

    @PostMapping
    public Profesional crear(@RequestBody ProfesionalRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{id}")
    public Profesional actualizar(@PathVariable UUID id, @RequestBody ProfesionalRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable UUID id) {
        service.eliminar(id);
    }
}