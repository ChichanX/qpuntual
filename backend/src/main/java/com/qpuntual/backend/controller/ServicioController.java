package com.qpuntual.backend.controller;

import com.qpuntual.backend.dto.ServicioRequest;
import com.qpuntual.backend.entity.Servicio;
import com.qpuntual.backend.service.ServicioService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/servicios")
public class ServicioController {

    private final ServicioService service;

    public ServicioController(ServicioService service) {
        this.service = service;
    }

    @GetMapping
    public List<Servicio> listar() {
        return service.listar();
    }

    @PostMapping
    public Servicio crear(@RequestBody ServicioRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{id}")
    public Servicio actualizar(@PathVariable UUID id, @RequestBody ServicioRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable UUID id) {
        service.eliminar(id);
    }
}