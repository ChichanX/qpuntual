package com.qpuntual.backend.controller;

import com.qpuntual.backend.dto.ActualizarHorarioRequest;
import com.qpuntual.backend.dto.HorarioProfesionalResponse;
import com.qpuntual.backend.service.HorarioService;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/horarios")
@CrossOrigin(origins = "http://localhost:4200")
public class HorarioController {

    private final HorarioService horarioService;

    public HorarioController(HorarioService horarioService) {
        this.horarioService = horarioService;
    }

    @GetMapping("/profesional/{profesionalId}")
    public HorarioProfesionalResponse obtener(@PathVariable UUID profesionalId) {
        return horarioService.obtener(profesionalId);
    }

    @PutMapping("/profesional/{profesionalId}")
    public HorarioProfesionalResponse actualizar(@PathVariable UUID profesionalId,
            @RequestBody ActualizarHorarioRequest request) {
        return horarioService.actualizar(profesionalId, request);
    }
}