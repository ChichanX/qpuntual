package com.qpuntual.backend.controller;

import com.qpuntual.backend.dto.PoliticaAntiNoShowRequest;
import com.qpuntual.backend.dto.PoliticaAntiNoShowResponse;
import com.qpuntual.backend.service.PoliticaAntiNoShowService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/politica-anti-no-show")
@CrossOrigin(origins = "http://localhost:4200")
public class PoliticaAntiNoShowController {

    private final PoliticaAntiNoShowService politicaService;

    public PoliticaAntiNoShowController(PoliticaAntiNoShowService politicaService) {
        this.politicaService = politicaService;
    }

    @GetMapping
    public PoliticaAntiNoShowResponse obtener() {
        return politicaService.obtener();
    }

    @PutMapping
    public PoliticaAntiNoShowResponse actualizar(@Valid @RequestBody PoliticaAntiNoShowRequest request) {
        return politicaService.actualizar(request);
    }
}